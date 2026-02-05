package net.qrxa.framework.common.storage.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * 分片上传任务信息
 *
 * <p>此类用于存储大文件分片上传的任务状态信息，支持以下核心功能：
 * <ul>
 *   <li>任务进度跟踪：记录已上传的分片索引</li>
 *   <li>断点续传：通过MD5识别未完成的上传任务</li>
 *   <li>用户隔离：每个任务绑定用户ID，确保安全性</li>
 *   <li>临时存储：存储在Redis中，默认24小时过期</li>
 * </ul>
 *
 * <p>存储结构：
 * <pre>
 * Redis Key: chunk:upload:{uploadId}
 * Redis Value: UploadTask对象序列化
 * TTL: 24小时
 * </pre>
 *
 * <p>使用场景示例：
 * <pre>
 * // 1. 初始化上传任务
 * UploadTask task = new UploadTask();
 * task.setUploadId(UUID);
 * task.setFileMd5("d41d8cd98f00b204e9800998ecf8427e");
 * task.setTotalChunks(20);
 * task.setUserId(currentUserId);
 *
 * // 2. 上传分片后更新进度
 * task.getUploadedChunks().add(0);  // 第0个分片上传成功
 * task.getUploadedChunks().add(1);  // 第1个分片上传成功
 *
 * // 3. 检查是否完成
 * if (task.isComplete()) {
 *     // 所有分片已上传，可以合并
 * }
 *
 * // 4. 查看进度
 * int progress = task.getProgress();  // 返回: 10 (表示10%)
 * </pre>
 *
 * @author qrxa
 * @date 2024/06/25
 * @see net.qrxa.framework.common.storage.service.ChunkUploadService
 */
@Data
public class UploadTask implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 上传任务ID
     *
     * <p>由系统生成的唯一标识符（UUID），用于标识一次上传任务。
     * <p>格式示例: "a1b2c3d4e5f6g7h8"
     * <p>用途:
     * <ul>
     *   <li>作为Redis缓存的key的一部分</li>
     *   <li>临时文件目录的命名</li>
     *   <li>客户端后续操作的凭证</li>
     * </ul>
     */
    private String uploadId;

    /**
     * 文件MD5值
     *
     * <p>整个文件的MD5哈希值，用于以下场景：
     * <ul>
     *   <li>断点续传：识别是否存在未完成的相同文件上传任务</li>
     *   <li>文件校验：合并分片后验证文件完整性</li>
     *   <li>去重：避免重复上传相同文件</li>
     * </ul>
     *
     * <p>格式: 32位十六进制字符串
     * <p>示例: "d41d8cd98f00b204e9800998ecf8427e"
     *
     * <p>注意: 客户端需在上传前计算整个文件的MD5值
     */
    private String fileMd5;

    /**
     * 原始文件名
     *
     * <p>用户上传的文件原始名称，包含扩展名。
     * <p>示例: "example.zip", "video.mp4"
     *
     * <p>用途:
     * <ul>
     *   <li>文件类型校验：提取扩展名验证是否允许上传</li>
     *   <li>日志记录：便于追踪和审计</li>
     *   <li>最终文件命名：可选择性保留或生成新文件名</li>
     * </ul>
     *
     * <p>注意: 最终存储时会使用UUID重命名，此字段仅用于记录和校验
     */
    private String fileName;

    /**
     * 文件总大小(字节)
     *
     * <p>整个文件的字节数，用于：
     * <ul>
     *   <li>大小限制校验：检查是否超过配置的最大文件大小</li>
     *   <li>分片数计算：totalChunks = ceil(fileSize / chunkSize)</li>
     *   <li>进度计算：计算上传百分比</li>
     * </ul>
     *
     * <p>示例: 104857600 (100MB)
     * <p>限制: 默认最大500MB (可通过配置修改)
     */
    private Long fileSize;

    /**
     * 分片大小(字节)
     *
     * <p>每个分片的大小，由服务端配置决定。
     * <p>默认值: 5MB (5242880 字节)
     *
     * <p>设计考虑：
     * <ul>
     *   <li>太小：分片数量多，HTTP请求开销大</li>
     *   <li>太大：单次上传失败成本高，断点续传效果差</li>
     *   <li>5MB：平衡网络开销和重传成本的最佳实践</li>
     * </ul>
     *
     * <p>注意: 最后一个分片的实际大小可能小于此值
     */
    private Long chunkSize;

    /**
     * 总分片数
     *
     * <p>文件被切分成的分片总数量。
     * <p>计算公式: totalChunks = ceil(fileSize / chunkSize)
     *
     * <p>示例:
     * <pre>
     * fileSize = 104857600 (100MB)
     * chunkSize = 5242880 (5MB)
     * totalChunks = ceil(100 / 5) = 20
     * </pre>
     *
     * <p>用途:
     * <ul>
     *   <li>进度计算：uploadedChunks.size() / totalChunks</li>
     *   <li>完成判断：uploadedChunks.size() == totalChunks</li>
     *   <li>分片索引校验：chunkIndex必须在[0, totalChunks-1]范围内</li>
     * </ul>
     */
    private Integer totalChunks;

    /**
     * 已上传分片索引集合
     *
     * <p>存储已成功上传的分片索引（从0开始）。
     * <p>使用HashSet确保：
     * <ul>
     *   <li>去重：防止重复记录同一分片</li>
     *   <li>快速查找：O(1)时间复杂度判断分片是否已上传</li>
     * </ul>
     *
     * <p>示例:
     * <pre>
     * uploadedChunks = {0, 1, 2, 5, 8}
     * 表示第 0, 1, 2, 5, 8 个分片已上传
     * 缺失第 3, 4, 6, 7... 分片需要继续上传
     * </pre>
     *
     * <p>断点续传场景：
     * <pre>
     * 用户上传到50%时网络中断
     * → uploadedChunks保存在Redis中
     * → 用户重新发起上传，携带相同的fileMd5
     * → 服务端返回uploadedChunks，客户端仅上传缺失的分片
     * </pre>
     */
    private Set<Integer> uploadedChunks = new HashSet<>();

    /**
     * 业务代码
     *
     * <p>标识此文件所属的业务模块，对应配置文件中的存储配置。
     *
     * <p>配置示例 (application-qrxa.yml):
     * <pre>
     * qrxa:
     *   storage:
     *     code:
     *       avatar: avatar      # 用户头像
     *       model: model        # AI模型文件
     *       dataset: dataset    # 数据集文件
     * </pre>
     *
     * <p>用途:
     * <ul>
     *   <li>存储路径：决定文件存储在哪个子目录</li>
     *   <li>文件类型限制：不同业务允许不同的文件扩展名</li>
     *   <li>大小限制：不同业务可设置不同的文件大小上限</li>
     * </ul>
     *
     * <p>示例: "model" → 文件将存储在 /storage/model/ 目录
     */
    private String code;

    /**
     * 上传用户ID
     *
     * <p>创建此上传任务的用户唯一标识符，用于：
     * <ul>
     *   <li>权限验证：确保用户只能操作自己的上传任务</li>
     *   <li>用户隔离：不同用户上传相同文件(MD5相同)时互不干扰</li>
     *   <li>审计追踪：记录文件由谁上传</li>
     * </ul>
     *
     * <p>安全机制：
     * <pre>
     * 用户A创建任务: uploadId="abc", userId=1
     * 用户B尝试上传分片到"abc"
     * → 系统检查: task.userId(1) != currentUserId(2)
     * → 抛出异常: "无权访问该上传任务"
     * </pre>
     *
     * <p>注意: 历史遗留数据可能为null，此时跳过权限验证（兼容性处理）
     */
    private Long userId;

    /**
     * 创建时间
     *
     * <p>上传任务的创建时间戳。
     *
     * <p>用途:
     * <ul>
     *   <li>任务过期判断：配合Redis TTL实现24小时自动清理</li>
     *   <li>日志分析：统计上传任务的时间分布</li>
     *   <li>故障排查：追溯任务创建时间</li>
     * </ul>
     *
     * <p>过期机制：
     * <pre>
     * 创建时间: 2024-01-01 10:00:00
     * Redis TTL: 24小时
     * 过期时间: 2024-01-02 10:00:00
     * → 超时后Redis自动删除任务和临时文件
     * </pre>
     */
    private Date createTime;

    /**
     * 判断所有分片是否已上传完成
     *
     * <p>通过比较已上传分片数量和总分片数量来判断。
     *
     * <p>逻辑:
     * <pre>
     * return uploadedChunks != null && uploadedChunks.size() == totalChunks;
     * </pre>
     *
     * <p>使用示例:
     * <pre>
     * if (task.isComplete()) {
     *     // 所有分片已上传，可以执行合并操作
     *     String filePath = chunkUploadService.mergeChunks(uploadId);
     * } else {
     *     // 仍有分片未上传，提示用户继续上传
     *     int progress = task.getProgress();
     *     return "上传进度: " + progress + "%";
     * }
     * </pre>
     *
     * @return true-所有分片已上传, false-仍有分片未上传
     */
    public boolean isComplete() {
        return uploadedChunks != null && uploadedChunks.size() == totalChunks;
    }

    /**
     * 获取上传进度百分比
     *
     * <p>计算公式:
     * <pre>
     * progress = (已上传分片数 / 总分片数) * 100
     * </pre>
     *
     * <p>返回值范围: 0-100 的整数
     *
     * <p>示例:
     * <pre>
     * totalChunks = 20
     * uploadedChunks = {0, 1, 2, 3, 4}  // 5个分片
     * progress = (5 / 20) * 100 = 25
     * → 返回: 25 (表示25%)
     * </pre>
     *
     * <p>边界处理:
     * <ul>
     *   <li>totalChunks为null或0 → 返回0</li>
     *   <li>uploadedChunks为空 → 返回0</li>
     *   <li>uploadedChunks.size() == totalChunks → 返回100</li>
     * </ul>
     *
     * <p>前端展示建议:
     * <pre>
     * int progress = task.getProgress();
     * // 展示: "上传中... 25%"
     * // 进度条: &lt;progress value="25" max="100"&gt;&lt;/progress&gt;
     * </pre>
     *
     * @return 上传进度百分比 (0-100)
     */
    public int getProgress() {
        if (totalChunks == null || totalChunks == 0) {
            return 0;
        }
        return (int) ((uploadedChunks.size() * 100.0) / totalChunks);
    }
}
