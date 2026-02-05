package net.qrxa.framework.common.storage.task;

import cn.hutool.core.io.FileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.storage.properties.ChunkUploadProperties;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.concurrent.TimeUnit;

/**
 * 分片上传临时文件清理定时任务
 *
 * <p>定时清理超过过期时间的临时分片文件，防止磁盘空间被占满。
 *
 * <h3>清理策略</h3>
 * <ul>
 *   <li>执行时间：每天凌晨 2:00（系统负载较低时段）</li>
 *   <li>清理对象：chunks 目录下所有子目录</li>
 *   <li>清理条件：目录最后修改时间超过配置的过期时间（默认 24 小时）</li>
 *   <li>清理方式：递归删除整个上传任务目录及其所有分片文件</li>
 * </ul>
 *
 * <h3>为什么需要定时清理？</h3>
 * <pre>
 * 问题场景：
 *   1. 用户上传到一半放弃，Redis 任务过期但临时文件残留
 *   2. 服务重启导致 Redis 缓存丢失，临时文件成为孤儿文件
 *   3. 异常中断（断电、崩溃）导致清理逻辑未执行
 *
 * 后果：
 *   - 磁盘空间被大量临时文件占满
 *   - 影响新文件上传
 *   - 增加备份和运维成本
 *
 * 解决方案：
 *   - 定时扫描临时目录
 *   - 根据文件修改时间判断是否过期
 *   - 自动清理过期文件，释放磁盘空间
 * </pre>
 *
 * <h3>安全机制</h3>
 * <ul>
 *   <li>仅清理超过过期时间的目录，避免误删正在上传的文件</li>
 *   <li>异常容错：单个目录清理失败不影响其他目录</li>
 *   <li>详细日志：记录清理的目录数量和释放的磁盘空间</li>
 *   <li>条件启用：通过配置开关控制，可随时禁用</li>
 * </ul>
 *
 * <h3>配置示例</h3>
 * <pre>
 * application-qrxa.yml:
 *   qrxa:
 *     storage:
 *       chunk:
 *         enabled: true           # 启用分片上传功能
 *         expire-hours: 24        # 过期时间（小时）
 *         temp-dir: chunks        # 临时目录名
 * </pre>
 *
 * <h3>执行示例</h3>
 * <pre>
 * 场景：临时目录结构
 *   /mnt/datahub/storage/chunks/
 *     ├── abc123/  (修改时间: 2024-02-03 10:00, 已过期)
 *     │   ├── 0
 *     │   ├── 1
 *     │   └── 2
 *     └── def456/  (修改时间: 2024-02-05 01:00, 未过期)
 *         ├── 0
 *         └── 1
 *
 * 执行时间：2024-02-05 02:00
 * 过期时间：24小时
 *
 * 清理结果：
 *   ✅ 删除 abc123/ 及其所有分片文件
 *   ⏭️ 跳过 def456/（未过期）
 *
 * 日志输出：
 *   [INFO] 开始清理过期分片文件: expireHours=24
 *   [INFO] 清理过期上传任务: uploadId=abc123, age=48h
 *   [INFO] 分片文件清理完成: total=1, cleaned=1, skipped=1
 * </pre>
 *
 * @author qrxa
 * @date 2024/02/05
 * @see ChunkUploadProperties
 * @see StorageProperties
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "qrxa.storage.chunk", name = "enabled", havingValue = "true")
public class ChunkCleanupTask {

    private final ChunkUploadProperties chunkProperties;
    private final StorageProperties storageProperties;

    /**
     * 定时清理过期的分片临时文件
     *
     * <p>执行频率：通过配置文件指定（默认：每天凌晨 2:00）
     * <p>配置项：qrxa.storage.chunk.cleanup-cron
     * <p>Cron 表达式格式：秒 分 时 日 月 周
     * <ul>
     *   <li>默认：0 0 2 * * ?（每天凌晨 2:00）</li>
     *   <li>示例：0 0 3 * * ?（每天凌晨 3:00）</li>
     *   <li>示例：0 0 *\/6 * * ?（每 6 小时执行一次）</li>
     * </ul>
     *
     * <h4>执行流程</h4>
     * <ol>
     *   <li>检查临时目录是否存在</li>
     *   <li>遍历所有上传任务子目录</li>
     *   <li>检查每个目录的最后修改时间</li>
     *   <li>删除超过过期时间的目录</li>
     *   <li>记录清理统计信息</li>
     * </ol>
     *
     * <h4>性能考虑</h4>
     * <pre>
     * - 默认凌晨2点执行：系统负载低，不影响用户上传
     * - 单线程顺序执行：避免磁盘 I/O 竞争
     * - 异常隔离：单个目录失败不影响其他目录清理
     * </pre>
     */
    @Scheduled(cron = "${qrxa.storage.chunk.cleanup-cron:0 0 2 * * ?}")
    public void cleanupExpiredChunks() {
        log.info("开始清理过期分片文件: expireHours={}", chunkProperties.getExpireHours());

        // 1. 构建临时目录路径
        String chunkBasePath = storageProperties.getLocation() + File.separator + chunkProperties.getTempDir();
        File chunkDir = new File(chunkBasePath);

        // 2. 检查目录是否存在
        if (!chunkDir.exists() || !chunkDir.isDirectory()) {
            log.debug("临时目录不存在，跳过清理: path={}", chunkBasePath);
            return;
        }

        // 3. 获取所有上传任务子目录
        File[] uploadDirs = chunkDir.listFiles(File::isDirectory);
        if (uploadDirs == null || uploadDirs.length == 0) {
            log.debug("临时目录为空，无需清理: path={}", chunkBasePath);
            return;
        }

        // 4. 计算过期时间戳（当前时间 - 过期小时数）
        long expireTimestamp = System.currentTimeMillis() -
                TimeUnit.HOURS.toMillis(chunkProperties.getExpireHours());

        // 5. 遍历清理过期目录
        int totalDirs = uploadDirs.length;
        int cleanedDirs = 0;
        long totalSize = 0;

        for (File uploadDir : uploadDirs) {
            try {
                long lastModified = uploadDir.lastModified();

                // 检查是否过期（目录修改时间早于过期时间戳）
                if (lastModified < expireTimestamp) {
                    String uploadId = uploadDir.getName();
                    long ageHours = TimeUnit.MILLISECONDS.toHours(System.currentTimeMillis() - lastModified);

                    // 计算目录大小（用于统计释放的磁盘空间）
                    long dirSize = FileUtil.size(uploadDir);

                    // 删除整个上传任务目录（包括所有分片文件）
                    boolean deleted = FileUtil.del(uploadDir);

                    if (deleted) {
                        cleanedDirs++;
                        totalSize += dirSize;
                        log.info("清理过期上传任务: uploadId={}, age={}h, size={}MB",
                                uploadId, ageHours, dirSize / 1024 / 1024);
                    } else {
                        log.warn("清理失败: uploadId={}, path={}", uploadId, uploadDir.getAbsolutePath());
                    }
                }
            } catch (Exception e) {
                // 单个目录清理失败不影响其他目录
                log.error("清理目录异常: path={}", uploadDir.getAbsolutePath(), e);
            }
        }

        // 6. 记录清理统计信息
        int skippedDirs = totalDirs - cleanedDirs;
        log.info("分片文件清理完成: total={}, cleaned={}, skipped={}, freedSpace={}MB",
                totalDirs, cleanedDirs, skippedDirs, totalSize / 1024 / 1024);
    }
}
