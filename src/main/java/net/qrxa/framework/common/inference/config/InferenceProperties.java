package net.qrxa.framework.common.inference.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 推理服务配置属性
 * 所有配置项必须在 application.yml 中显式配置，否则应用将无法启动
 * 
 * @author wangjian
 * @date 2026/01/30
 */
@Data
@Validated
@ConfigurationProperties(prefix = "qrxa.inference")
public class InferenceProperties {

    /**
     * 是否启用 DJL 推理服务
     */
    @NotNull(message = "qrxa.inference.enabled 必须配置")
    private Boolean enabled;

    /**
     * 模型缓存最大数量
     */
    @NotNull(message = "qrxa.inference.max-cache-size 必须配置")
    @Min(value = 1, message = "qrxa.inference.max-cache-size 必须大于 0")
    private Integer maxCacheSize;

    /**
     * Predictor 池大小 (每个模型)
     */
    @NotNull(message = "qrxa.inference.predictor-pool-size 必须配置")
    @Min(value = 1, message = "qrxa.inference.predictor-pool-size 必须大于 0")
    private Integer predictorPoolSize;

    /**
     * 推理线程数
     */
    @NotNull(message = "qrxa.inference.inference-threads 必须配置")
    @Min(value = 1, message = "qrxa.inference.inference-threads 必须大于 0")
    private Integer inferenceThreads;

    /**
     * 默认输入尺寸
     */
    @NotNull(message = "qrxa.inference.default-input-size 必须配置")
    @Min(value = 1, message = "qrxa.inference.default-input-size 必须大于 0")
    private Integer defaultInputSize;

    /**
     * 默认置信度阈值
     */
    @NotNull(message = "qrxa.inference.default-conf-threshold 必须配置")
    private Float defaultConfThreshold;

    /**
     * 默认 NMS 阈值
     */
    @NotNull(message = "qrxa.inference.default-nms-threshold 必须配置")
    private Float defaultNmsThreshold;

    /**
     * 是否启用 GPU
     */
    @NotNull(message = "qrxa.inference.use-gpu 必须配置")
    private Boolean useGpu;

    /**
     * 推理超时时间 (毫秒)
     */
    @NotNull(message = "qrxa.inference.inference-timeout-ms 必须配置")
    @Min(value = 1000, message = "qrxa.inference.inference-timeout-ms 必须大于 1000")
    private Long inferenceTimeoutMs;
}
