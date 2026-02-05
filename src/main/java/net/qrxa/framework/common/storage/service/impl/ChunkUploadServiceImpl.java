package net.qrxa.framework.common.storage.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.CacheConstants;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import net.qrxa.framework.common.storage.dto.ChunkUploadInitRequest;
import net.qrxa.framework.common.storage.dto.ChunkUploadInitResponse;
import net.qrxa.framework.common.storage.entity.UploadTask;
import net.qrxa.framework.common.storage.properties.ChunkUploadProperties;
import net.qrxa.framework.common.storage.properties.FileProperties;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import net.qrxa.framework.common.storage.service.ChunkUploadService;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.redis.manager.GenericCacheManager;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static net.qrxa.framework.common.constants.CacheConstants.CHUNK_LOCK_PREFIX;

/**
 * 分片上传服务实现类
 *
 * <p>提供大文件分片上传的完整实现，支持断点续传、并发上传和安全验证。
 *
 * <h3>核心功能实现</h3>
 * <ul>
 *   <li>任务初始化：创建上传任务，支持断点续传检测</li>
 *   <li>分片上传：接收并保存文件分片，支持幂等性和并发控制</li>
 *   <li>分片合并：流式合并文件，MD5完整性校验</li>
 *   <li>进度跟踪：实时记录上传进度到Redis</li>
 *   <li>权限验证：确保用户只能操作自己的上传任务</li>
 *   <li>资源清理：自动清理临时文件和过期缓存</li>
 * </ul>
 *
 * <h3>技术实现亮点</h3>
 * <ul>
 *   <li>Redis分布式锁：防止并发上传时的uploadedChunks更新冲突</li>
 *   <li>自旋重试机制：锁获取失败时最多重试10次，每次等待50ms</li>
 *   <li>流式文件合并：使用FileOutputStream逐个追加分片，避免OOM</li>
 *   <li>幂等性设计：重复上传同一分片会跳过，不抛异常</li>
 *   <li>用户隔离：MD5映射键包含userId，不同用户互不干扰</li>
 *   <li>故障恢复：合并失败时自动删除不完整文件并清理缓存</li>
 * </ul>
 *
 * <h3>存储架构</h3>
 * <pre>
 * Redis存储:
 *   chunk:upload:{uploadId}        → UploadTask对象 (24h TTL)
 *   chunk:md5:{md5}:{userId}       → uploadId映射 (24h TTL，支持断点续传)
 *   chunk:lock:{uploadId}          → 分布式锁 (5s TTL，并发控制)
 *
 * 文件系统存储:
 *   临时分片: {location}/chunks/{uploadId}/0
 *                                         /1
 *                                         /...
 *   最终文件: {location}/{code}/{uuid}.{ext}
 *
 * 示例路径:
 *   临时: /mnt/datahub/storage/chunks/a1b2c3d4/0
 *   最终: /mnt/datahub/storage/model/e5f6g7h8.onnx
 * </pre>
 *
 * <h3>并发控制机制</h3>
 * <pre>
 * 问题: 多个分片并发上传时，同时更新uploadedChunks会导致数据丢失
 *
 * 解决方案: Redis分布式锁 + 自旋重试
 *   1. 尝试获取锁: setIfAbsent(lockKey, "1", 5秒)
 *   2. 获取成功:
 *      → 读取任务 → 更新uploadedChunks → 保存任务 → 释放锁
 *   3. 获取失败:
 *      → 等待50ms → 重试 (最多10次)
 *   4. 重试耗尽:
 *      → 抛出异常 "更新分片状态失败，请重试"
 * </pre>
 *
 * <h3>安全机制</h3>
 * <ul>
 *   <li>用户隔离: 每个任务绑定userId，通过validateTaskOwnership()验证所有权</li>
 *   <li>文件类型白名单: 根据业务代码限制允许的文件扩展名</li>
 *   <li>文件大小限制: 默认500MB，可配置</li>
 *   <li>MD5完整性校验: 合并后验证文件MD5，防止传输损坏</li>
 *   <li>自动过期: 24小时未完成的任务自动从Redis删除</li>
 * </ul>
 *
 * <h3>配置依赖</h3>
 * <pre>
 * application-qrxa.yml:
 *   qrxa:
 *     storage:
 *       location: /mnt/datahub/storage      # 存储根目录
 *       chunk:
 *         enabled: true                     # 启用分片上传
 *         chunk-size: 5                     # 分片大小(MB)
 *         temp-dir: chunks                  # 临时目录名
 *         expire-hours: 24                  # 任务过期时间
 *         max-file-size: 500                # 单文件最大大小(MB)
 *       code:
 *         model:
 *           directory: model                # 业务目录
 *           file-suffix: onnx,pt,pth        # 允许的文件类型
 * </pre>
 *
 * @author qrxa
 * @date 2024/06/25
 * @see ChunkUploadService
 * @see UploadTask
 * @see ChunkUploadProperties
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChunkUploadServiceImpl implements ChunkUploadService {

    /**
     * 通用缓存管理器（替代 RedisTemplate，提供类型安全和统一异常处理）
     */
    private final GenericCacheManager cacheManager;

    /**
     * 分片上传配置属性
     */
    private final ChunkUploadProperties chunkProperties;

    /**
     * 文件存储配置属性
     */
    private final StorageProperties storageProperties;

    /**
     * {@inheritDoc}
     *
     * <h4>实现细节</h4>
     * <ol>
     *   <li>获取当前登录用户ID（通过Spring Security上下文）</li>
     *   <li>校验文件大小：fileSize ≤ maxFileSize * 1024 * 1024</li>
     *   <li>校验业务代码：确保code在配置文件中存在</li>
     *   <li>校验文件后缀：提取扩展名，检查是否在白名单中</li>
     *   <li>断点续传检测：
     *     <ul>
     *       <li>构建MD5映射键：chunk:md5:{md5}:{userId}</li>
     *       <li>从Redis查询是否存在未完成任务</li>
     *       <li>存在则验证所有权，返回已有任务</li>
     *     </ul>
     *   </li>
     *   <li>创建新任务：
     *     <ul>
     *       <li>生成uploadId：使用Hutool的fastSimpleUUID()</li>
     *       <li>计算总分片数：ceil(fileSize / chunkSize)</li>
     *       <li>初始化UploadTask对象</li>
     *       <li>存储到Redis，设置24小时TTL</li>
     *       <li>建立MD5映射，方便断点续传</li>
     *     </ul>
     *   </li>
     * </ol>
     *
     * <h4>断点续传逻辑示例</h4>
     * <pre>
     * 场景1: 用户第一次上传
     *   → Redis中无MD5映射
     *   → 创建新任务，uploadedChunks = []
     *   → 返回 resumed = false
     *
     * 场景2: 用户上传到50%后中断，重新发起上传
     *   → Redis中存在MD5映射: chunk:md5:{md5}:{userId} → uploadId123
     *   → 从Redis加载任务: uploadedChunks = [0,1,2,...,9]
     *   → 验证userId匹配
     *   → 返回已有任务，resumed = true
     *   → 客户端仅上传缺失的分片
     *
     * 场景3: 用户A和用户B上传相同文件
     *   → 用户A的MD5键: chunk:md5:{md5}:1001 → uploadIdA
     *   → 用户B的MD5键: chunk:md5:{md5}:1002 → uploadIdB
     *   → 两个任务互不干扰
     * </pre>
     */
    @Override
    public ChunkUploadInitResponse initUpload(ChunkUploadInitRequest request) {
        // 1. 获取当前登录用户ID（用于任务所有权绑定和用户隔离）
        Long currentUserId = SecurityUtils.getCurrentUserId();

        // 2. 校验文件大小（防止上传超大文件占满磁盘）
        long maxBytes = chunkProperties.getMaxFileSize() * 1024 * 1024;
        ServiceAssert.state(request.getFileSize() <= maxBytes,
                "文件大小超过限制，最大允许" + chunkProperties.getMaxFileSize() + "MB");

        // 3. 校验业务代码（确保code在配置文件中定义）
        FileProperties fileProperties = storageProperties.getFilePropertiesByCode(request.getCode());
        ServiceAssert.notNull(fileProperties, "无效的业务代码: " + request.getCode());

        // 4. 校验文件后缀（防止上传不允许的文件类型）
        validateFileSuffix(request.getFileName(), fileProperties);

        // 5. 检查是否有未完成的上传任务（断点续传核心逻辑）
        // MD5键包含userId，实现用户隔离
        String md5Key = CacheConstants.CHUNK_FILE_MD5_PREFIX + request.getFileMd5() + ":" + currentUserId;
        String existingUploadId = cacheManager.get(md5Key, String.class);

        if (existingUploadId != null) {
            UploadTask existingTask = getUploadTask(existingUploadId);
            if (existingTask != null) {
                // 验证任务所有权（双重保险，虽然MD5键已包含userId）
                validateTaskOwnership(existingTask, currentUserId);
                log.info("发现未完成的上传任务，启用断点续传: uploadId={}, userId={}, progress={}%",
                        existingUploadId, currentUserId, existingTask.getProgress());
                return buildResponse(existingTask, true);
            }
        }

        // 6. 创建新任务
        String uploadId = IdUtil.fastSimpleUUID();
        // 计算总分片数：向上取整确保最后一个小分片也被包含
        int totalChunks = (int) Math.ceil((double) request.getFileSize() / chunkProperties.getChunkSizeBytes());

        UploadTask task = new UploadTask();
        task.setUploadId(uploadId);
        task.setFileMd5(request.getFileMd5());
        task.setFileName(request.getFileName());
        task.setFileSize(request.getFileSize());
        task.setChunkSize(chunkProperties.getChunkSizeBytes());
        task.setTotalChunks(totalChunks);
        task.setCode(request.getCode());
        task.setUserId(currentUserId);  // 设置任务所有者（安全关键）
        task.setCreateTime(new Date());

        // 7. 存储任务到Redis（设置24小时TTL）
        saveUploadTask(task);

        // 8. 存储MD5映射（用于断点续传，包含用户ID隔离）
        // 键格式: chunk:md5:{md5}:{userId} → uploadId
        cacheManager.set(md5Key, uploadId, chunkProperties.getExpireHours(), TimeUnit.HOURS);

        log.info("初始化分片上传任务: uploadId={}, userId={}, fileName={}, totalChunks={}",
                uploadId, currentUserId, request.getFileName(), totalChunks);

        return buildResponse(task, false);
    }

    /**
     * {@inheritDoc}
     *
     * <h4>实现细节</h4>
     * <ol>
     *   <li>从Redis加载上传任务</li>
     *   <li>验证任务所有权（确保当前用户是任务创建者）</li>
     *   <li>验证分片索引范围：[0, totalChunks-1]</li>
     *   <li>幂等性检查：如果分片已上传，直接返回（不抛异常）</li>
     *   <li>保存分片文件：
     *     <ul>
     *       <li>构建路径：{location}/chunks/{uploadId}/{chunkIndex}</li>
     *       <li>创建父目录（如果不存在）</li>
     *       <li>调用MultipartFile.transferTo()写入文件</li>
     *     </ul>
     *   </li>
     *   <li>更新上传进度：使用分布式锁更新uploadedChunks</li>
     * </ol>
     *
     * <h4>幂等性设计</h4>
     * <pre>
     * 问题: 网络不稳定时，客户端可能重复上传同一分片
     *
     * 解决方案: 检查uploadedChunks是否包含该索引
     *   if (uploadedChunks.contains(chunkIndex)) {
     *       return;  // 跳过，不抛异常
     *   }
     *
     * 好处:
     *   - 客户端可以安全重试
     *   - 不需要额外的去重逻辑
     *   - 简化错误处理
     * </pre>
     *
     * <h4>并发上传示例</h4>
     * <pre>
     * 客户端同时上传分片0、1、2：
     *   线程1: uploadChunk(uploadId, 0, chunk0)
     *   线程2: uploadChunk(uploadId, 1, chunk1)
     *   线程3: uploadChunk(uploadId, 2, chunk2)
     *
     * 文件写入（并发安全，写入不同文件）:
     *   → /chunks/uploadId/0
     *   → /chunks/uploadId/1
     *   → /chunks/uploadId/2
     *
     * Redis更新（分布式锁保护）:
     *   → 线程1获取锁 → uploadedChunks.add(0) → 释放锁
     *   → 线程2获取锁 → uploadedChunks.add(1) → 释放锁
     *   → 线程3获取锁 → uploadedChunks.add(2) → 释放锁
     * </pre>
     */
    @Override
    public void uploadChunk(String uploadId, Integer chunkIndex, MultipartFile chunk) {
        // 1. 加载上传任务（从Redis）
        UploadTask task = getUploadTask(uploadId);
        ServiceAssert.notNull(task, "上传任务不存在或已过期");

        // 2. 验证任务所有权（安全关键：防止用户上传分片到他人任务）
        Long currentUserId = SecurityUtils.getCurrentUserId();
        validateTaskOwnership(task, currentUserId);

        // 3. 验证分片索引有效性
        ServiceAssert.state(chunkIndex >= 0 && chunkIndex < task.getTotalChunks(),
                "分片索引无效，有效范围: 0-" + (task.getTotalChunks() - 1));

        // 4. 幂等性检查：如果分片已上传，直接返回
        if (task.getUploadedChunks().contains(chunkIndex)) {
            log.debug("分片已存在，跳过: uploadId={}, chunkIndex={}", uploadId, chunkIndex);
            return;
        }

        // 5. 保存分片到临时目录
        // 路径示例: /mnt/datahub/storage/chunks/a1b2c3d4/0
        String chunkPath = getChunkPath(uploadId, chunkIndex);
        File chunkFile = new File(chunkPath);
        FileUtil.mkParentDirs(chunkFile);  // 确保父目录存在

        try {
            // 将MultipartFile写入磁盘
            chunk.transferTo(chunkFile);
        } catch (IOException e) {
            log.error("保存分片失败: uploadId={}, chunkIndex={}", uploadId, chunkIndex, e);
            throw new ServiceException("保存分片失败: " + e.getMessage());
        }

        // 6. 使用Redis分布式锁更新已上传分片记录（并发安全）
        updateUploadedChunks(uploadId, chunkIndex);

        log.info("分片上传成功: uploadId={}, chunkIndex={}/{}, progress={}%",
                uploadId, chunkIndex, task.getTotalChunks(), task.getProgress());
    }

    /**
     * {@inheritDoc}
     *
     * <h4>实现细节</h4>
     * <ol>
     *   <li>加载上传任务并验证所有权</li>
     *   <li>检查所有分片是否已上传完成</li>
     *   <li>再次校验业务代码和文件后缀（防御性编程）</li>
     *   <li>生成最终文件路径：
     *     <ul>
     *       <li>目录：根据业务代码获取（如：model、dataset）</li>
     *       <li>文件名：UUID + 原始扩展名</li>
     *       <li>相对路径：/model/a1b2c3d4.onnx</li>
     *       <li>绝对路径：/mnt/datahub/storage/model/a1b2c3d4.onnx</li>
     *     </ul>
     *   </li>
     *   <li>流式合并分片：
     *     <ul>
     *       <li>使用FileOutputStream按顺序追加分片</li>
     *       <li>避免一次性加载所有分片到内存（防止OOM）</li>
     *       <li>每个分片通过Files.copy()追加写入</li>
     *     </ul>
     *   </li>
     *   <li>MD5完整性校验：
     *     <ul>
     *       <li>计算合并后文件的MD5</li>
     *       <li>与任务中的fileMd5对比</li>
     *       <li>不匹配则删除文件并抛异常</li>
     *     </ul>
     *   </li>
     *   <li>清理资源：
     *     <ul>
     *       <li>删除临时分片目录</li>
     *       <li>删除Redis任务缓存</li>
     *       <li>删除Redis分布式锁</li>
     *       <li>删除MD5映射</li>
     *     </ul>
     *   </li>
     * </ol>
     *
     * <h4>流式合并算法</h4>
     * <pre>
     * // 问题: 100MB文件切成20个分片，如果一次性加载会占用100MB内存
     * // 解决: 使用FileOutputStream逐个追加，内存占用仅为单个分片大小(5MB)
     *
     * try (FileOutputStream fos = new FileOutputStream(finalFile)) {
     *     for (int i = 0; i &lt; totalChunks; i++) {
     *         File chunk = chunks[i];
     *         Files.copy(chunk.toPath(), fos);  // 追加写入，不关闭流
     *     }
     * }  // 自动关闭流
     *
     * 优势:
     *   - 内存占用恒定（不随文件大小增长）
     *   - 支持超大文件合并（如500MB）
     *   - try-with-resources自动关闭流
     * </pre>
     *
     * <h4>MD5校验重要性</h4>
     * <pre>
     * 场景1: 网络传输错误导致分片损坏
     *   → 合并后MD5不匹配
     *   → 删除已合并文件
     *   → 提示用户重新上传
     *
     * 场景2: 客户端错误计算MD5
     *   → 所有分片正常，但合并后MD5与客户端提供的不一致
     *   → 拒绝文件，防止存储错误数据
     *
     * 场景3: 恶意篡改
     *   → 客户端提供MD5为A，但实际上传文件MD5为B
     *   → 校验失败，防止安全风险
     * </pre>
     *
     * <h4>故障恢复机制</h4>
     * <pre>
     * 合并失败时的清理策略:
     *   1. IOException（磁盘满、权限不足）:
     *      → 删除部分合并的文件（避免磁盘碎片）
     *      → 不清理临时分片（用户可重试）
     *      → 抛出异常提示用户
     *
     *   2. MD5不匹配:
     *      → 删除已合并文件
     *      → 清理所有临时分片和缓存
     *      → 要求用户重新上传（无法修复）
     * </pre>
     */
    @Override
    public String mergeChunks(String uploadId) {
        // 1. 加载任务并验证所有权
        UploadTask task = getUploadTask(uploadId);
        ServiceAssert.notNull(task, "上传任务不存在或已过期");

        Long currentUserId = SecurityUtils.getCurrentUserId();
        validateTaskOwnership(task, currentUserId);

        // 2. 检查所有分片是否已上传完成
        ServiceAssert.state(task.isComplete(), "分片未上传完整，已上传: " +
                task.getUploadedChunks().size() + "/" + task.getTotalChunks());

        // 3. 再次校验业务配置（防御性编程：防止配置在上传过程中被修改）
        FileProperties fileProperties = storageProperties.getFilePropertiesByCode(task.getCode());
        ServiceAssert.notNull(fileProperties, "无效的业务代码: " + task.getCode());

        // 4. 再次校验文件后缀（防御性编程）
        validateFileSuffix(task.getFileName(), fileProperties);

        // 5. 生成最终文件路径
        String directory = storageProperties.getFileDirectoryByCode(task.getCode());
        String suffix = FileUtil.getSuffix(task.getFileName());
        String finalFileName = IdUtil.fastSimpleUUID() + "." + suffix;
        String relativePath = File.separator + directory + File.separator + finalFileName;
        String absolutePath = storageProperties.getLocation() + relativePath;

        File finalFile = new File(absolutePath);
        FileUtil.mkParentDirs(finalFile);  // 确保目录存在

        // 6. 流式合并分片（使用try-with-resources自动关闭流）
        try (FileOutputStream fos = new FileOutputStream(finalFile)) {
            for (int i = 0; i < task.getTotalChunks(); i++) {
                File chunkFile = new File(getChunkPath(uploadId, i));
                // 校验分片文件存在（防止文件被意外删除）
                ServiceAssert.state(chunkFile.exists(), "分片文件不存在: " + i);
                // 追加写入，不关闭输出流
                Files.copy(chunkFile.toPath(), fos);
            }
        } catch (IOException e) {
            log.error("合并分片失败: uploadId={}", uploadId, e);
            // 删除部分合并的文件，避免磁盘碎片
            FileUtil.del(finalFile);
            throw new ServiceException("合并分片失败: " + e.getMessage());
        }

        // 7. 文件大小二次校验（防止文件大小与声明不符）
        long actualFileSize = finalFile.length();
        if (actualFileSize != task.getFileSize()) {
            log.error("文件大小校验失败: uploadId={}, expected={}bytes, actual={}bytes",
                    uploadId, task.getFileSize(), actualFileSize);
            // 删除大小不符的文件
            FileUtil.del(finalFile);
            // 清理所有临时文件和缓存
            cleanupUpload(uploadId, task);
            throw new ServiceException(String.format("文件大小校验失败，预期%dMB，实际%dMB，请重新上传",
                    task.getFileSize() / 1024 / 1024, actualFileSize / 1024 / 1024));
        }

        // 8. MD5完整性校验（关键：确保文件未损坏）
        String mergedMd5 = SecureUtil.md5(finalFile);
        if (!mergedMd5.equalsIgnoreCase(task.getFileMd5())) {
            log.error("MD5校验失败: uploadId={}, expected={}, actual={}",
                    uploadId, task.getFileMd5(), mergedMd5);
            // 删除已合并的错误文件
            FileUtil.del(finalFile);
            // 清理所有临时文件和缓存
            cleanupUpload(uploadId, task);
            throw new ServiceException("文件校验失败，MD5不匹配，请重新上传");
        }

        // 9. 清理临时文件和Redis缓存
        long startTime = System.currentTimeMillis();
        cleanupUpload(uploadId, task);
        long mergeTime = System.currentTimeMillis() - startTime;

        log.info("分片合并完成: uploadId={}, fileName={}, path={}, fileSize={}MB, mergeTime={}ms",
                uploadId, task.getFileName(), relativePath,
                task.getFileSize() / 1024 / 1024, mergeTime);

        return relativePath;
    }

    /**
     * {@inheritDoc}
     *
     * <h4>实现细节</h4>
     * <ol>
     *   <li>从Redis加载上传任务</li>
     *   <li>验证任务所有权（如果任务存在）</li>
     *   <li>调用cleanupUpload()清理资源</li>
     * </ol>
     *
     * <h4>幂等性设计</h4>
     * <pre>
     * 如果任务不存在（已过期或已删除）:
     *   → 直接返回，不抛异常
     *   → 客户端可安全重试
     * </pre>
     */
    @Override
    public void cancelUpload(String uploadId) {
        UploadTask task = getUploadTask(uploadId);
        if (task != null) {
            // 验证任务所有权（防止用户取消他人的上传任务）
            Long currentUserId = SecurityUtils.getCurrentUserId();
            validateTaskOwnership(task, currentUserId);

            cleanupUpload(uploadId, task);
            log.info("取消上传任务: uploadId={}, userId={}", uploadId, currentUserId);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <h4>实现细节</h4>
     * <ol>
     *   <li>从Redis加载上传任务</li>
     *   <li>验证任务所有权（如果任务存在）</li>
     *   <li>返回任务对象（包含进度信息）</li>
     * </ol>
     *
     * <h4>返回值说明</h4>
     * <pre>
     * 任务存在:
     *   → 返回UploadTask对象
     *   → 客户端可通过getProgress()获取进度百分比
     *   → 客户端可通过isComplete()判断是否完成
     *
     * 任务不存在:
     *   → 返回null
     *   → 可能原因：任务已过期（24小时）或uploadId错误
     * </pre>
     */
    @Override
    public UploadTask getUploadProgress(String uploadId) {
        UploadTask task = getUploadTask(uploadId);
        if (task != null) {
            // 验证任务所有权（防止用户查看他人的上传进度）
            Long currentUserId = SecurityUtils.getCurrentUserId();
            validateTaskOwnership(task, currentUserId);
        }
        return task;
    }

    // ==================== 私有方法 ====================

    /**
     * 验证任务所有权
     *
     * <p>确保当前用户只能操作自己创建的上传任务。
     *
     * <h4>安全验证</h4>
     * <pre>
     * 1. 检查任务是否有userId（必须字段）
     * 2. 验证task.userId == currentUserId
     * 3. 不匹配则抛出异常，防止跨用户访问
     * </pre>
     *
     * <h4>安全场景示例</h4>
     * <pre>
     * 用户A创建任务: uploadId="abc123", userId=1001
     * 用户B尝试上传分片:
     *   → SecurityUtils.getCurrentUserId() = 1002
     *   → task.getUserId() = 1001
     *   → 1001 != 1002
     *   → 抛出异常: "无权访问该上传任务"
     * </pre>
     *
     * @param task          上传任务对象
     * @param currentUserId 当前登录用户ID
     * @throws ServiceException 如果任务缺少userId或用户不是任务所有者
     */
    private void validateTaskOwnership(UploadTask task, Long currentUserId) {
        // 验证任务必须有userId（所有新任务都会设置此字段）
        ServiceAssert.notNull(task.getUserId(), "上传任务数据异常，缺少用户信息");

        // 记录安全审计日志
        if (!task.getUserId().equals(currentUserId)) {
            log.warn("用户尝试访问他人的上传任务: uploadId={}, taskOwner={}, currentUser={}",
                    task.getUploadId(), task.getUserId(), currentUserId);
        }

        // 验证当前用户是否为任务所有者
        ServiceAssert.isTrue(task.getUserId().equals(currentUserId), "无权访问该上传任务");
    }

    /**
     * 校验文件后缀是否在白名单中
     *
     * <p>安全机制：防止用户上传不允许的文件类型（如：可执行文件、脚本等）
     *
     * <h4>校验逻辑</h4>
     * <ol>
     *   <li>提取文件扩展名（不区分大小写）</li>
     *   <li>检查是否有后缀名（防止无扩展名文件）</li>
     *   <li>如果配置了白名单，检查后缀是否在白名单中</li>
     * </ol>
     *
     * <h4>配置示例</h4>
     * <pre>
     * application-qrxa.yml:
     *   qrxa:
     *     storage:
     *       code:
     *         model:
     *           file-suffix: onnx,pt,pth,pkl  # 仅允许AI模型文件
     *         avatar:
     *           file-suffix: jpg,jpeg,png,gif # 仅允许图片
     * </pre>
     *
     * @param fileName       文件名（如：model.onnx）
     * @param fileProperties 业务配置（包含允许的文件后缀）
     * @throws ServiceException 如果文件无后缀或后缀不在白名单中
     */
    private void validateFileSuffix(String fileName, FileProperties fileProperties) {
        // 提取文件后缀（如：model.onnx → onnx）
        String suffix = FileUtil.getSuffix(fileName);

        // 验证文件必须有后缀名
        ServiceAssert.state(StrUtil.isNotBlank(suffix), "文件必须有后缀名");

        // 获取允许的文件后缀配置（如：onnx,pt,pth）
        String allowedSuffixes = fileProperties.getFileSuffix();
        if (StrUtil.isNotBlank(allowedSuffixes)) {
            // 构建白名单集合（不区分大小写）
            Set<String> allowedSet = Set.of(allowedSuffixes.toLowerCase().split(","));

            // 验证文件类型在白名单中
            ServiceAssert.isTrue(allowedSet.contains(suffix.toLowerCase()),
                    "不支持的文件类型: " + suffix + "，允许类型: " + allowedSuffixes);
        }
    }

    /**
     * 使用Redis分布式锁更新已上传分片集合
     *
     * <p>并发控制：防止多个分片同时上传时，uploadedChunks更新冲突导致数据丢失。
     *
     * <h4>问题场景</h4>
     * <pre>
     * 无锁情况下的并发冲突:
     *   时刻T1: 线程A读取task，uploadedChunks = [0]
     *   时刻T2: 线程B读取task，uploadedChunks = [0]
     *   时刻T3: 线程A添加索引1，uploadedChunks = [0, 1]，写回Redis
     *   时刻T4: 线程B添加索引2，uploadedChunks = [0, 2]，写回Redis
     *   结果: 索引1丢失！最终uploadedChunks = [0, 2]
     * </pre>
     *
     * <h4>解决方案：Redis分布式锁 + 自旋重试</h4>
     * <pre>
     * 1. 尝试获取锁：setIfAbsent(lockKey, "1", 5秒)
     *    - 成功：返回true，获得锁
     *    - 失败：返回false，锁已被其他线程持有
     *
     * 2. 获取锁成功：
     *    → 读取任务 → 更新uploadedChunks → 保存任务 → 释放锁
     *
     * 3. 获取锁失败：
     *    → 等待50ms → 重试（最多10次）
     *    → 重试耗尽 → 抛出异常
     *
     * 4. finally确保锁释放:
     *    → 防止死锁
     *    → 即使发生异常也会释放
     * </pre>
     *
     * <h4>自旋参数设计</h4>
     * <pre>
     * 最大重试次数: 10次
     * 等待间隔: 50ms
     * 最大等待时间: 10 * 50ms = 500ms
     * 锁超时时间: 5秒（防止死锁）
     *
     * 为什么选择这些参数?
     *   - 50ms: 足够短，不影响用户体验
     *   - 10次: 总等待500ms，适合大多数并发场景
     *   - 5秒锁超时: 正常操作在毫秒级完成，5秒足以防止死锁
     * </pre>
     *
     * <h4>异常处理</h4>
     * <pre>
     * InterruptedException:
     *   → 恢复中断标志: Thread.currentThread().interrupt()
     *   → 抛出业务异常，停止重试
     *
     * 重试耗尽:
     *   → 说明并发冲突严重或Redis故障
     *   → 抛出异常，客户端可重新上传该分片
     * </pre>
     *
     * @param uploadId   上传任务ID
     * @param chunkIndex 已上传的分片索引
     * @throws ServiceException 如果更新失败或被中断
     */
    private void updateUploadedChunks(String uploadId, Integer chunkIndex) {
        String lockKey = CHUNK_LOCK_PREFIX + uploadId;
        String taskKey = CacheConstants.CHUNK_UPLOAD_PREFIX + uploadId;

        // 自旋锁，最多重试10次
        int maxRetries = 10;
        for (int i = 0; i < maxRetries; i++) {
            // 尝试获取分布式锁（5秒超时，防止死锁）
            if (cacheManager.tryLock(lockKey, "1", 5, TimeUnit.SECONDS)) {
                try {
                    // 成功获取锁，执行临界区操作
                    UploadTask task = cacheManager.get(taskKey, UploadTask.class);
                    if (task != null) {
                        // 更新已上传分片集合
                        task.getUploadedChunks().add(chunkIndex);
                        // 保存回Redis，重置TTL
                        cacheManager.set(taskKey, task, chunkProperties.getExpireHours(), TimeUnit.HOURS);
                    }
                    return;  // 更新成功，返回
                } finally {
                    // 确保锁释放（即使发生异常）
                    cacheManager.releaseLock(lockKey, "1");
                }
            }

            // 锁获取失败，等待后重试
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                // 恢复中断标志
                Thread.currentThread().interrupt();
                throw new ServiceException("更新分片状态被中断");
            }
        }

        // 重试耗尽，更新失败
        throw new ServiceException("更新分片状态失败，请重试");
    }

    /**
     * 从Redis获取上传任务
     *
     * @param uploadId 上传任务ID
     * @return 上传任务对象，如果任务不存在或已过期则返回null
     */
    private UploadTask getUploadTask(String uploadId) {
        String key = CacheConstants.CHUNK_UPLOAD_PREFIX + uploadId;
        return cacheManager.get(key, UploadTask.class);
    }

    /**
     * 保存上传任务到Redis
     *
     * <p>设置24小时TTL，超时自动删除
     *
     * @param task 上传任务对象
     */
    private void saveUploadTask(UploadTask task) {
        String key = CacheConstants.CHUNK_UPLOAD_PREFIX + task.getUploadId();
        cacheManager.set(key, task, chunkProperties.getExpireHours(), TimeUnit.HOURS);
    }

    /**
     * 获取分片文件的临时存储路径
     *
     * <p>路径格式: {location}/chunks/{uploadId}/{chunkIndex}
     * <p>示例: /mnt/datahub/storage/chunks/a1b2c3d4/0
     *
     * @param uploadId   上传任务ID
     * @param chunkIndex 分片索引
     * @return 分片文件的绝对路径
     */
    private String getChunkPath(String uploadId, int chunkIndex) {
        return storageProperties.getLocation() + File.separator +
                chunkProperties.getTempDir() + File.separator +
                uploadId + File.separator + chunkIndex;
    }

    /**
     * 清理上传任务的所有资源
     *
     * <p>执行以下清理操作：
     * <ol>
     *   <li>删除临时分片目录及所有分片文件</li>
     *   <li>删除Redis中的任务缓存</li>
     *   <li>删除Redis中的分布式锁</li>
     *   <li>删除Redis中的MD5映射</li>
     * </ol>
     *
     * <h4>调用时机</h4>
     * <ul>
     *   <li>分片合并成功后</li>
     *   <li>用户主动取消上传</li>
     *   <li>MD5校验失败后</li>
     * </ul>
     *
     * @param uploadId 上传任务ID
     * @param task     上传任务对象（用于获取MD5）
     */
    private void cleanupUpload(String uploadId, UploadTask task) {
        // 1. 删除临时分片目录（递归删除所有分片文件）
        String chunkDir = storageProperties.getLocation() + File.separator +
                chunkProperties.getTempDir() + File.separator + uploadId;
        FileUtil.del(chunkDir);

        // 2. 删除Redis缓存
        cacheManager.delete(CacheConstants.CHUNK_UPLOAD_PREFIX + uploadId);
        cacheManager.delete(CHUNK_LOCK_PREFIX + uploadId);

        // 3. 删除MD5映射（如果任务和MD5存在）
        if (task != null && task.getFileMd5() != null && task.getUserId() != null) {
            String md5Key = CacheConstants.CHUNK_FILE_MD5_PREFIX + task.getFileMd5() + ":" + task.getUserId();
            cacheManager.delete(md5Key);
        }
    }

    /**
     * 构建初始化响应对象
     *
     * <p>根据是否为断点续传，返回不同的uploadedChunks：
     * <ul>
     *   <li>新任务：uploadedChunks = []（空集合）</li>
     *   <li>续传任务：uploadedChunks = 实际已上传分片索引集合</li>
     * </ul>
     *
     * @param task    上传任务对象
     * @param resumed 是否为断点续传任务
     * @return 初始化响应对象
     */
    private ChunkUploadInitResponse buildResponse(UploadTask task, boolean resumed) {
        ChunkUploadInitResponse response = new ChunkUploadInitResponse();
        response.setUploadId(task.getUploadId());
        response.setChunkSize(task.getChunkSize());
        response.setTotalChunks(task.getTotalChunks());
        // 新任务返回空集合，续传任务返回已上传分片列表
        response.setUploadedChunks(resumed ? task.getUploadedChunks() : Collections.emptySet());
        response.setResumed(resumed);
        return response;
    }
}
