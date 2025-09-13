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
 *
 */
@Configuration
@EnableConfigurationProperties({OnnxProperties.class})
@RequiredArgsConstructor
public class OnnxAutoConfiguration {
    private final OnnxProperties properties;
    private final StorageProperties storageProperties;

    @Bean
    public DetectionService detectionService() {
        return new DetectionServiceImpl(properties, storageProperties);
    }

    @Bean
    public ClassificationService classificationService() {
        return new ClassificationServiceImpl(properties, storageProperties);
    }
}
