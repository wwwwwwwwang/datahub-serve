package net.qrxa.framework.common.storage.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 分片上传配置属性
 *
 * @author qrxa
 */
@Data
@ConfigurationProperties(prefix = "qrxa.storage.chunk")
public class ChunkUploadProperties {

    /**
     * 是否启用分片上传
     */
    private Boolean enabled = true;

    /**
     * 分片大小(MB)，默认5MB
     */
    private Long chunkSize = 5L;

    /**
     * 获取分片大小(字节)
     */
    public Long getChunkSizeBytes() {
        return chunkSize * 1024 * 1024;
    }

    /**
     * 临时文件目录
     */
    private String tempDir = "chunks";

    /**
     * 上传任务过期时间(小时)
     */
    private Integer expireHours = 24;

    /**
     * 单文件最大大小(MB)
     */
    private Long maxFileSize = 500L;

    /**
     * 定时清理任务的 Cron 表达式
     * <p>默认：每天凌晨 2:00 执行
     * <p>格式：秒 分 时 日 月 周
     * <p>示例：
     * <ul>
     *   <li>0 0 2 * * ? - 每天凌晨 2:00</li>
     *   <li>0 0 3 * * ? - 每天凌晨 3:00</li>
     *   <li>0 30 1 * * ? - 每天凌晨 1:30</li>
     * </ul>
     */
    private String cleanupCron = "0 0 2 * * ?";
}
