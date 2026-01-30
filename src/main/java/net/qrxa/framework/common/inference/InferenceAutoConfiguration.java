package net.qrxa.framework.common.inference;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.inference.config.InferenceProperties;
import net.qrxa.framework.common.inference.manager.ModelCacheManager;
import net.qrxa.framework.common.inference.service.ModelInferenceService;
import net.qrxa.framework.common.inference.service.impl.DjlModelInferenceServiceImpl;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DJL 推理模块自动配置
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Configuration
@EnableConfigurationProperties({ InferenceProperties.class })
@ConditionalOnProperty(prefix = "qrxa.inference", name = "enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class InferenceAutoConfiguration {

    private final InferenceProperties inferenceProperties;
    private final StorageProperties storageProperties;

    /**
     * 模型缓存管理器
     */
    @Bean
    public ModelCacheManager modelCacheManager() {
        return new ModelCacheManager(inferenceProperties);
    }

    /**
     * 模型推理服务
     */
    @Bean
    public ModelInferenceService modelInferenceService(ModelCacheManager modelCacheManager) {
        return new DjlModelInferenceServiceImpl(modelCacheManager, inferenceProperties, storageProperties);
    }
}
