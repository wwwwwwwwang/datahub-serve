package net.qrxa.framework.common.openai;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.openai.properties.OpenAiProperties;
import net.qrxa.framework.common.openai.service.OpenAiService;
import net.qrxa.framework.common.openai.service.impl.DouBaoOpenAiServiceImpl;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import net.qrxa.framework.common.storage.service.FileStorage;
import net.qrxa.framework.common.storage.service.impl.LocalFileStorage;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 *
 */
@Configuration
@EnableConfigurationProperties({OpenAiProperties.class})
@RequiredArgsConstructor
public class OpenAiAutoConfiguration {
    private final OpenAiProperties properties;

    @Bean
    public OpenAiService openAiService(){
        return new DouBaoOpenAiServiceImpl(properties);
    }
}
