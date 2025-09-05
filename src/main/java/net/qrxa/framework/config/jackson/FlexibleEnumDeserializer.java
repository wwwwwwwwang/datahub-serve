package net.qrxa.framework.config.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.EnumDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.lang.reflect.Method;

/**
 * 灵活的枚举反序列化器
 * 支持多种方式的枚举值反序列化：
 * 1. 枚举名称（大小写不敏感）
 * 2. 数字编码
 * 3. 自定义字段值
 */
@Slf4j
public class FlexibleEnumDeserializer extends StdScalarDeserializer<Enum<?>> implements ContextualDeserializer {
    
    private static final long serialVersionUID = 1L;
    private final EnumDeserializer delegate;
    private final Class<Enum<?>> enumClass;

    @SuppressWarnings("unchecked")
    public FlexibleEnumDeserializer(EnumDeserializer delegate) {
        super((Class<Enum<?>>) delegate.handledType());
        this.delegate = delegate;
        this.enumClass = (Class<Enum<?>>) delegate.handledType();
        log.debug("创建枚举反序列化器: {}", enumClass.getName());
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Enum<?> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getValueAsString();
        if (value == null || value.isEmpty()) {
            return null;
        }

        log.debug("尝试反序列化枚举值: {} -> {}", value, enumClass.getName());

        // 1. 尝试通过枚举名称匹配（大小写不敏感）
        for (Enum<?> enumConstant : enumClass.getEnumConstants()) {
            if (enumConstant.name().equalsIgnoreCase(value)) {
                log.debug("通过枚举名称匹配成功: {}", enumConstant);
                return enumConstant;
            }
        }

        // 2. 尝试通过数字编码匹配
        try {
            int code = Integer.parseInt(value);
            // 查找getCode方法
            Method getCode = findMethod(enumClass, "getCode");
            if (getCode != null) {
                for (Enum<?> enumConstant : enumClass.getEnumConstants()) {
                    Object enumCode = getCode.invoke(enumConstant);
                    if (enumCode instanceof Number && ((Number) enumCode).intValue() == code) {
                        log.debug("通过编码匹配成功: {} -> {}", code, enumConstant);
                        return enumConstant;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("编码匹配失败: {}", e.getMessage());
        }

        // 3. 尝试通过description匹配
        try {
            Method getDescription = findMethod(enumClass, "getDescription");
            if (getDescription != null) {
                for (Enum<?> enumConstant : enumClass.getEnumConstants()) {
                    Object description = getDescription.invoke(enumConstant);
                    if (description != null && description.toString().equalsIgnoreCase(value)) {
                        log.debug("通过描述匹配成功: {} -> {}", value, enumConstant);
                        return enumConstant;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("描述匹配失败: {}", e.getMessage());
        }

        // 4. 尝试委托给原始反序列化器
        try {
            return (Enum<?>) delegate.deserialize(p, ctxt);
        } catch (Exception e) {
            log.debug("委托原始反序列化器失败: {}", e.getMessage());
        }

        String errorMsg = String.format("无法将值 '%s' 转换为枚举类型 %s", value, enumClass.getName());
        log.error(errorMsg);
        throw new IllegalArgumentException(errorMsg);
    }

    private Method findMethod(Class<?> clazz, String methodName) {
        try {
            return clazz.getMethod(methodName);
        } catch (NoSuchMethodException e) {
            log.debug("未找到方法 {}.{}", clazz.getName(), methodName);
            return null;
        }
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) {
        return this;
    }
} 