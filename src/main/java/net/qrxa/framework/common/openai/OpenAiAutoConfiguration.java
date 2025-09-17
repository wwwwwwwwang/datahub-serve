package net.qrxa.framework.common.openai;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.openai.properties.OpenAiProperties;
import net.qrxa.framework.common.openai.service.OpenAiService;
import net.qrxa.framework.common.openai.service.impl.DouBaoOpenAiServiceImpl;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OPENAI自动配置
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
