package net.qrxa.framework.config.web;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.GroupedOpenApi;
import org.springdoc.core.SpringDocConfigProperties;
import org.springdoc.core.SpringDocConfiguration;
import org.springdoc.core.customizers.OpenApiCustomiser;
import org.springdoc.webmvc.ui.SwaggerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Map;

/**
 * Knife4j和OpenAPI配置类
 * 用于配置API文档相关功能
 */
@Configuration
@Slf4j
public class Knife4jConfig {

    /**
     * 配置OpenAPI基本信息
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("清如许API文档")
                        .description("API 接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("清如许")
                                .url("http://localhost:9004/")))
                // 添加JWT认证配置
                .components(new Components()
                        .addSecuritySchemes("Authorization", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .in(SecurityScheme.In.HEADER)
                                .name("Authorization")))
                .addSecurityItem(new SecurityRequirement().addList("Authorization"));
    }

    /**
     * 配置默认分组
     */
    @Bean
    public GroupedOpenApi defaultApi() {
        return GroupedOpenApi.builder()
                .group("default")
                .pathsToMatch("/**")
                .build();
    }

    /**
     * 配置SpringDoc高级设置
     * 确保swagger-config正确加载
     */
    @Bean
    @Primary
    public SpringDocConfiguration springDocConfiguration() {
        log.info("初始化SpringDocConfiguration...");
        return new SpringDocConfiguration();
    }

    /**
     * 配置Swagger UI
     * 确保swagger-config端点正确响应
     */
    @Bean
    @Primary
    public SwaggerConfig swaggerConfig() {
        log.info("初始化SwaggerConfig...");
        return new SwaggerConfig();
    }

    /**
     * 自定义OpenAPI配置，增强泛型类型处理
     * 解决Result<T>中data字段不显示具体类型字段的问题
     */
    @Bean
    public OpenApiCustomiser openApiCustomiser() {
        return openApi -> {
            // 获取所有模型的schemas
            openApi.getComponents().getSchemas().forEach((key, schema) -> {
                // 处理所有属性
                if (schema.getProperties() != null) {
                    // 如果是Result类，特殊处理data字段
                    if (key.startsWith("Result")) {
                        Schema dataSchema = (Schema) schema.getProperties().get("data");
                        if (dataSchema != null && dataSchema.get$ref() == null) {
                            // 设置additionalProperties为true，允许显示动态属性
                            dataSchema.setAdditionalProperties(true);
                        }
                    }
                }
            });
        };
    }
}