package net.qrxa.framework.common.onnx;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.onnx.properties.OnnxProperties;
import net.qrxa.framework.common.onnx.service.ClassificationService;
import net.qrxa.framework.common.onnx.service.DetectionService;
import net.qrxa.framework.common.onnx.service.Impl.ClassificationServiceImpl;
import net.qrxa.framework.common.onnx.service.Impl.DetectionServiceImpl;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ONNX 自动配置类
 * 
 * @deprecated 该模块已废弃，请使用新的 DJL 推理模块
 *             {@link net.qrxa.framework.common.inference.InferenceAutoConfiguration}
 *             新模块提供更好的性能、动态配置和模型缓存功能
 */
@Deprecated
@Configuration
@EnableConfigurationProperties({ OnnxProperties.class })
@RequiredArgsConstructor
public class OnnxAutoConfiguration {
    private final OnnxProperties properties;
    private final StorageProperties storageProperties;

    /**
     * @deprecated 请使用
     *             {@link net.qrxa.framework.common.inference.service.ModelInferenceService}
     */
    @Deprecated
    @Bean
    public DetectionService detectionService() {
        return new DetectionServiceImpl(properties, storageProperties);
    }

    /**
     * @deprecated 请使用
     *             {@link net.qrxa.framework.common.inference.service.ModelInferenceService}
     */
    @Deprecated
    @Bean
    public ClassificationService classificationService() {
        return new ClassificationServiceImpl(properties, storageProperties);
    }
}
