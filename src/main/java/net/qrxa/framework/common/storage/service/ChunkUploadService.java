package net.qrxa.framework.common.storage.service;

import net.qrxa.framework.common.storage.dto.ChunkUploadInitRequest;
import net.qrxa.framework.common.storage.dto.ChunkUploadInitResponse;
import net.qrxa.framework.common.storage.entity.UploadTask;
import org.springframework.web.multipart.MultipartFile;

/**
 * 分片上传服务接口
 *
 * <p>提供大文件分片上传的核心功能，支持断点续传和并发上传。
 *
 * <h3>核心功能</h3>
 * <ul>
 *   <li>初始化上传：创建上传任务，返回uploadId和分片信息</li>
 *   <li>分片上传：接收并保存单个文件分片</li>
 *   <li>分片合并：将所有分片合并为完整文件，并进行MD5校验</li>
 *   <li>断点续传：通过MD5识别未完成的任务，返回已上传分片列表</li>
 *   <li>进度查询：实时获取上传进度</li>
 *   <li>取消上传：清理临时文件和缓存</li>
 * </ul>
 *
 * <h3>标准上传流程</h3>
 * <pre>
 * 1. 客户端计算文件MD5
 * 2. 调用 initUpload() 初始化上传任务
 *    → 服务端返回 uploadId, chunkSize, totalChunks
 * 3. 客户端将文件切分成多个分片（每片5MB）
 * 4. 循环调用 uploadChunk() 上传每个分片
 *    → 可并发上传多个分片（建议3-5个并发）
 * 5. 所有分片上传完成后，调用 mergeChunks()
 *    → 服务端合并分片、校验MD5、清理临时文件
 * 6. 返回最终文件路径
 * </pre>
 *
 * <h3>断点续传流程</h3>
 * <pre>
 * 1. 网络中断，上传失败（如：已上传50%）
 * 2. 用户重新发起上传，携带相同的 fileMd5
 * 3. 调用 initUpload()
 *    → 服务端检测到相同MD5的未完成任务
 *    → 返回 uploadId 和 uploadedChunks = {0,1,2,...,9}
 * 4. 客户端比对已上传分片，仅上传缺失的分片
 * 5. 继续正常上传流程
 * </pre>
 *
 * <h3>安全机制</h3>
 * <ul>
 *   <li>用户隔离：每个任务绑定userId，用户只能操作自己的任务</li>
 *   <li>文件校验：合并后验证MD5，防止文件损坏</li>
 *   <li>类型限制：根据业务代码限制允许上传的文件类型</li>
 *   <li>大小限制：默认单文件最大500MB</li>
 *   <li>自动清理：24小时未完成的任务自动过期删除</li>
 * </ul>
 *
 * <h3>存储结构</h3>
 * <pre>
 * Redis:
 *   chunk:upload:{uploadId} → UploadTask对象（24小时TTL）
 *   chunk:md5:{md5}:{userId} → uploadId映射（24小时TTL）
 *   chunk:lock:{uploadId} → 并发锁（5秒TTL）
 *
 * 文件系统:
 *   临时目录: /storage/chunks/{uploadId}/0
 *                                      /1
 *                                      /...
 *   最终文件: /storage/{code}/{uuid}.{ext}
 * </pre>
 *
 * @author qrxa
 * @date 2024/06/25
 * @see UploadTask
 * @see net.qrxa.framework.common.storage.controller.StorageController
 */
public interface ChunkUploadService {

    /**
     * 初始化分片上传任务
     *
     * <p>此方法会执行以下操作：
     * <ol>
     *   <li>校验文件大小是否超过限制（默认500MB）</li>
     *   <li>校验业务代码是否有效</li>
     *   <li>校验文件扩展名是否在白名单中</li>
     *   <li>检查是否存在相同MD5的未完成任务（断点续传）</li>
     *   <li>创建新的上传任务（或返回已有任务）</li>
     *   <li>计算总分片数：totalChunks = ceil(fileSize / chunkSize)</li>
     *   <li>存储任务到Redis，设置24小时过期</li>
     *   <li>建立MD5到uploadId的映射（用于断点续传）</li>
     * </ol>
     *
     * <h4>断点续传逻辑</h4>
     * <pre>
     * 如果检测到相同MD5且属于同一用户的未完成任务：
     *   → 返回已有任务的uploadId
     *   → 返回uploadedChunks（已上传的分片索引）
     *   → 设置 resumed = true
     *   → 客户端可继续上传缺失的分片
     *
     * 否则创建新任务：
     *   → 生成新的uploadId（UUID）
     *   → uploadedChunks为空集合
     *   → 设置 resumed = false
     * </pre>
     *
     * <h4>使用示例</h4>
     * <pre>
     * ChunkUploadInitRequest request = new ChunkUploadInitRequest();
     * request.setFileMd5("d41d8cd98f00b204e9800998ecf8427e");
     * request.setFileName("large-video.mp4");
     * request.setFileSize(104857600L);  // 100MB
     * request.setCode("model");
     *
     * ChunkUploadInitResponse response = chunkUploadService.initUpload(request);
     * // 返回:
     * // {
     * //   "uploadId": "a1b2c3d4e5f6",
     * //   "chunkSize": 5242880,      // 5MB
     * //   "totalChunks": 20,
     * //   "uploadedChunks": [],
     * //   "resumed": false
     * // }
     * </pre>
     *
     * @param request 初始化请求，包含文件MD5、文件名、文件大小、业务代码
     * @return 初始化响应，包含uploadId、分片大小、总分片数、已上传分片列表
     * @throws net.qrxa.framework.common.exception.base.ServiceException 如果：
     *         <ul>
     *           <li>文件大小超过限制</li>
     *           <li>业务代码无效</li>
     *           <li>文件类型不在白名单中</li>
     *           <li>用户未登录</li>
     *         </ul>
     */
    ChunkUploadInitResponse initUpload(ChunkUploadInitRequest request);

    /**
     * 上传单个分片文件
     *
     * <p>此方法会执行以下操作：
     * <ol>
     *   <li>从Redis获取上传任务，验证任务是否存在</li>
     *   <li>验证任务所有权（当前用户是否为任务创建者）</li>
     *   <li>校验分片索引是否在有效范围 [0, totalChunks-1]</li>
     *   <li>检查分片是否已上传（幂等性：重复上传会跳过）</li>
     *   <li>保存分片到临时目录：/storage/chunks/{uploadId}/{chunkIndex}</li>
     *   <li>使用Redis分布式锁更新已上传分片记录</li>
     * </ol>
     *
     * <h4>幂等性设计</h4>
     * <pre>
     * 如果分片已存在（uploadedChunks包含该索引）：
     *   → 记录debug日志
     *   → 直接返回，不抛异常
     *   → 客户端可安全重试
     * </pre>
     *
     * <h4>并发控制</h4>
     * <pre>
     * 使用Redis分布式锁（chunk:lock:{uploadId}）确保：
     *   → 多个分片并发上传时，uploadedChunks更新不冲突
     *   → 锁超时时间：5秒
     *   → 自旋重试：最多10次，每次等待50ms
     * </pre>
     *
     * <h4>文件存储路径</h4>
     * <pre>
     * 临时路径: {storageLocation}/chunks/{uploadId}/{chunkIndex}
     * 示例: /mnt/datahub/storage/chunks/a1b2c3d4e5f6/0
     *                                              /1
     *                                              /2
     * </pre>
     *
     * <h4>使用示例</h4>
     * <pre>
     * // 客户端切分文件后，循环上传每个分片
     * for (int i = 0; i &lt; totalChunks; i++) {
     *     byte[] chunkData = readChunk(file, i * chunkSize, chunkSize);
     *     MultipartFile chunk = new MockMultipartFile("chunk", chunkData);
     *     chunkUploadService.uploadChunk(uploadId, i, chunk);
     * }
     *
     * // 或者并发上传（建议3-5个并发）
     * ExecutorService executor = Executors.newFixedThreadPool(5);
     * for (int i = 0; i &lt; totalChunks; i++) {
     *     final int index = i;
     *     executor.submit(() -&gt; {
     *         uploadChunk(uploadId, index, chunks[index]);
     *     });
     * }
     * </pre>
     *
     * @param uploadId   上传任务ID（由initUpload返回）
     * @param chunkIndex 分片索引，从0开始，范围：[0, totalChunks-1]
     * @param chunk      分片文件数据
     * @throws net.qrxa.framework.common.exception.base.ServiceException 如果：
     *         <ul>
     *           <li>上传任务不存在或已过期</li>
     *           <li>当前用户不是任务所有者</li>
     *           <li>分片索引超出有效范围</li>
     *           <li>文件保存失败（磁盘空间不足等）</li>
     *           <li>Redis锁获取失败（并发冲突严重）</li>
     *         </ul>
     */
    void uploadChunk(String uploadId, Integer chunkIndex, MultipartFile chunk);

    /**
     * 合并所有分片为完整文件
     *
     * <p>此方法会执行以下操作：
     * <ol>
     *   <li>从Redis获取上传任务，验证任务是否存在</li>
     *   <li>验证任务所有权（当前用户是否为任务创建者）</li>
     *   <li>检查所有分片是否已上传完成</li>
     *   <li>再次校验业务代码和文件扩展名</li>
     *   <li>生成最终文件路径：/storage/{code}/{uuid}.{ext}</li>
     *   <li>按顺序读取分片并合并到最终文件（使用NIO流式处理）</li>
     *   <li>计算合并后文件的MD5，与原始MD5对比</li>
     *   <li>MD5校验通过后，清理临时分片文件和Redis缓存</li>
     *   <li>返回文件相对路径</li>
     * </ol>
     *
     * <h4>完整性校验</h4>
     * <pre>
     * 1. 检查所有分片文件是否存在
     *    → 缺失分片会抛出异常
     *
     * 2. 合并完成后计算MD5
     *    → 对比任务中的 fileMd5
     *    → 不匹配会删除文件并抛出异常
     *
     * 3. 校验失败的处理
     *    → 删除已合并的文件
     *    → 清理所有临时文件
     *    → 删除Redis缓存
     *    → 提示用户重新上传
     * </pre>
     *
     * <h4>合并算法</h4>
     * <pre>
     * // 使用FileOutputStream流式合并，避免内存溢出
     * try (FileOutputStream fos = new FileOutputStream(finalFile)) {
     *     for (int i = 0; i &lt; totalChunks; i++) {
     *         File chunkFile = new File(chunkPath + i);
     *         Files.copy(chunkFile.toPath(), fos);  // 追加写入
     *     }
     * }
     * </pre>
     *
     * <h4>清理策略</h4>
     * <pre>
     * 合并成功后自动清理：
     *   1. 删除临时分片目录: /storage/chunks/{uploadId}/
     *   2. 删除Redis任务: chunk:upload:{uploadId}
     *   3. 删除Redis锁: chunk:lock:{uploadId}
     *   4. 删除MD5映射: chunk:md5:{md5}:{userId}
     * </pre>
     *
     * <h4>最终文件路径</h4>
     * <pre>
     * 相对路径格式: /{code}/{uuid}.{ext}
     * 示例:
     *   - 原始文件名: video.mp4
     *   - 业务代码: model
     *   - 生成路径: /model/a1b2c3d4e5f6g7h8.mp4
     *
     * 完整URL:
     *   - 存储位置: /mnt/datahub/storage/model/a1b2c3d4e5f6g7h8.mp4
     *   - 访问URL: http://datahub.example.com/storage/model/a1b2c3d4e5f6g7h8.mp4
     * </pre>
     *
     * <h4>使用示例</h4>
     * <pre>
     * // 所有分片上传完成后
     * try {
     *     String filePath = chunkUploadService.mergeChunks(uploadId);
     *     // 返回: "/model/a1b2c3d4e5f6g7h8.mp4"
     *
     *     // 保存到数据库
     *     ModelFile modelFile = new ModelFile();
     *     modelFile.setFilePath(filePath);
     *     modelFile.setFileName("video.mp4");
     *     modelFileMapper.insert(modelFile);
     *
     * } catch (ServiceException e) {
     *     // 处理合并失败
     *     if (e.getMessage().contains("MD5不匹配")) {
     *         // 提示用户文件损坏，需要重新上传
     *     }
     * }
     * </pre>
     *
     * @param uploadId 上传任务ID
     * @return 最终文件的相对路径，格式: /{code}/{uuid}.{ext}
     * @throws net.qrxa.framework.common.exception.base.ServiceException 如果：
     *         <ul>
     *           <li>上传任务不存在或已过期</li>
     *           <li>当前用户不是任务所有者</li>
     *           <li>分片未上传完整（uploadedChunks.size() != totalChunks）</li>
     *           <li>分片文件缺失或损坏</li>
     *           <li>MD5校验失败（文件损坏）</li>
     *           <li>磁盘空间不足</li>
     *           <li>文件I/O异常</li>
     *         </ul>
     */
    String mergeChunks(String uploadId);

    /**
     * 取消上传任务
     *
     * <p>此方法会执行以下清理操作：
     * <ol>
     *   <li>从Redis获取上传任务</li>
     *   <li>验证任务所有权（当前用户是否为任务创建者）</li>
     *   <li>删除临时分片目录及所有分片文件</li>
     *   <li>删除Redis中的任务缓存</li>
     *   <li>删除Redis中的并发锁</li>
     *   <li>删除Redis中的MD5映射</li>
     * </ol>
     *
     * <h4>使用场景</h4>
     * <ul>
     *   <li>用户主动取消上传</li>
     *   <li>上传失败需要重新开始</li>
     *   <li>上传错误的文件，需要重新上传</li>
     * </ul>
     *
     * <h4>幂等性</h4>
     * <pre>
     * 重复调用此方法是安全的：
     *   - 如果任务不存在，不会抛异常
     *   - 如果文件已删除，不会抛异常
     *   - 如果Redis缓存已过期，不会抛异常
     * </pre>
     *
     * <h4>注意事项</h4>
     * <pre>
     * 1. 取消后需要重新调用 initUpload() 创建新任务
     * 2. 断点续传将失效（MD5映射已删除）
     * 3. 已上传的分片将被永久删除
     * </pre>
     *
     * <h4>使用示例</h4>
     * <pre>
     * // 用户点击取消按钮
     * try {
     *     chunkUploadService.cancelUpload(uploadId);
     *     // 清理成功，可提示用户
     *     return "上传已取消";
     * } catch (ServiceException e) {
     *     // 无权操作或任务不存在
     *     return e.getMessage();
     * }
     *
     * // 重新上传
     * ChunkUploadInitResponse newTask = chunkUploadService.initUpload(request);
     * </pre>
     *
     * @param uploadId 上传任务ID
     * @throws net.qrxa.framework.common.exception.base.ServiceException 如果：
     *         <ul>
     *           <li>任务存在但当前用户不是所有者（权限不足）</li>
     *         </ul>
     */
    void cancelUpload(String uploadId);

    /**
     * 获取上传任务的进度信息
     *
     * <p>此方法会执行以下操作：
     * <ol>
     *   <li>从Redis获取上传任务</li>
     *   <li>验证任务所有权（当前用户是否为任务创建者）</li>
     *   <li>返回完整的任务信息，包括已上传分片列表</li>
     * </ol>
     *
     * <h4>返回信息</h4>
     * <pre>
     * UploadTask {
     *   uploadId: "a1b2c3d4e5f6"
     *   fileMd5: "d41d8cd98f00b204e9800998ecf8427e"
     *   fileName: "video.mp4"
     *   fileSize: 104857600
     *   chunkSize: 5242880
     *   totalChunks: 20
     *   uploadedChunks: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]  // 已上传10个分片
     *   code: "model"
     *   userId: 1001
     *   createTime: "2024-01-01 10:00:00"
     *   progress: 50    // 通过 getProgress() 计算得出
     *   complete: false // 通过 isComplete() 判断
     * }
     * </pre>
     *
     * <h4>前端轮询示例</h4>
     * <pre>
     * // 每秒查询一次进度
     * setInterval(() =&gt; {
     *     fetch(`/storage/chunk/progress/${uploadId}`)
     *         .then(res =&gt; res.json())
     *         .then(task =&gt; {
     *             updateProgressBar(task.progress);
     *             if (task.complete) {
     *                 // 上传完成，调用合并接口
     *                 mergeChunks(uploadId);
     *             }
     *         });
     * }, 1000);
     * </pre>
     *
     * <h4>断点续传场景</h4>
     * <pre>
     * 1. 用户上传到50%时关闭浏览器
     * 2. 重新打开页面，调用 initUpload() 获得 uploadId
     * 3. 调用 getUploadProgress(uploadId) 获取已上传分片
     * 4. 比对 uploadedChunks，仅上传缺失的分片
     * </pre>
     *
     * @param uploadId 上传任务ID
     * @return 上传任务完整信息，如果任务不存在则返回null
     * @throws net.qrxa.framework.common.exception.base.ServiceException 如果：
     *         <ul>
     *           <li>任务存在但当前用户不是所有者（权限不足）</li>
     *         </ul>
     */
    UploadTask getUploadProgress(String uploadId);
}
