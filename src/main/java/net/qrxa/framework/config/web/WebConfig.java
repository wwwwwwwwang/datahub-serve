package net.qrxa.framework.config.web;

import io.undertow.server.DefaultByteBufferPool;
import io.undertow.websockets.jsr.WebSocketDeploymentInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.undertow.UndertowServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 配置跨域、拦截器等Web相关功能
 *
 * @date 2024/01/01
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    @Value("${undertow.buffer-size:1024}")
    private int bufferSize;

    @Value("${undertow.direct-buffers:true}")
    private boolean directBuffers;
    // CORS配置已移至SecurityConfig类中集中管理

    /**
     * 配置资源处理器
     * 用于处理上传文件的存储路径和Swagger文档资源
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射Swagger文档资源路径
        registry.addResourceHandler("/doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    /**
     * 配置Undertow的WebSocket缓冲池
     * 使用DefaultByteBufferPool作为默认实现
     * 配置与undertow全局配置保持一致
     *
     * @return WebServerFactoryCustomizer实例
     */
    @Bean
    public WebServerFactoryCustomizer<UndertowServletWebServerFactory> undertowWebSocketCustomizer() {
        return factory -> factory.addDeploymentInfoCustomizers(deploymentInfo -> {
            WebSocketDeploymentInfo webSocketDeploymentInfo = new WebSocketDeploymentInfo();

            // 创建缓冲池，配置与undertow全局配置保持一致
            webSocketDeploymentInfo.setBuffers(new DefaultByteBufferPool(directBuffers, bufferSize));

            deploymentInfo.addServletContextAttribute(
                    WebSocketDeploymentInfo.ATTRIBUTE_NAME,
                    webSocketDeploymentInfo
            );
        });
    }
}