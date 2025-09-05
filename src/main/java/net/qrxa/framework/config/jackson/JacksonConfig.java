package net.qrxa.framework.config.jackson;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.config.web.support.DateFormatConstants;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson全局配置
 * 用于配置全局的JSON序列化和反序列化行为
 */
@Slf4j
@Configuration
@AutoConfigureBefore(JacksonAutoConfiguration.class)
public class JacksonConfig {

    @Bean
    @Primary
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return builder -> {
            log.info("初始化Jackson配置...");
            
            // 使用统一的日期格式常量
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DateFormatConstants.STANDARD_DATETIME_PATTERN);
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(DateFormatConstants.STANDARD_DATE_PATTERN);
            
            // 注册枚举反序列化模块
            SimpleModule enumModule = new SimpleModule("EnumModule");
            EnumDeserializerModifier modifier = new EnumDeserializerModifier();
            enumModule.setDeserializerModifier(modifier);
            log.info("注册枚举反序列化修改器: {}", EnumDeserializerModifier.class.getName());

            // 注册Java 8日期时间模块和Date类型处理
            JavaTimeModule javaTimeModule = new JavaTimeModule();
            
            // 添加LocalDateTime处理器
            javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
            javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter));
            
            // 添加LocalDate处理器
            javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));
            javaTimeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter));
            
            log.info("注册Java Time模块，使用日期格式: {}", DateFormatConstants.STANDARD_DATETIME_PATTERN);

            // 全局禁用特性配置
            builder.featuresToDisable(
                    SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
                    DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                    SerializationFeature.WRITE_ENUMS_USING_INDEX  // 禁用枚举索引序列化
                )
                .modules(enumModule, javaTimeModule)
                .dateFormat(new SimpleDateFormat(DateFormatConstants.STANDARD_DATETIME_PATTERN)); // 为java.util.Date配置格式
            
            log.info("Jackson配置完成");
        };
    }

    @Bean
    @Primary
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        log.info("创建ObjectMapper实例...");
        // 使用builder创建ObjectMapper，builder已经通过上面的自定义器配置好了
        return builder.build();
    }
} 