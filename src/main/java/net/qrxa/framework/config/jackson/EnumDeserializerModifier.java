package net.qrxa.framework.config.jackson;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.BeanDeserializerModifier;
import com.fasterxml.jackson.databind.deser.std.EnumDeserializer;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import lombok.extern.slf4j.Slf4j;

/**
 * 枚举反序列化修改器
 * 用于自定义枚举类的反序列化行为
 */
@Slf4j
public class EnumDeserializerModifier extends BeanDeserializerModifier {
    
    @Override
    public JsonDeserializer<?> modifyEnumDeserializer(DeserializationConfig config,
                                                     JavaType type,
                                                     BeanDescription beanDesc,
                                                     JsonDeserializer<?> deserializer) {
        if (deserializer instanceof EnumDeserializer) {
            log.info("修改枚举类型 {} 的反序列化器", type.getRawClass().getName());
            return new FlexibleEnumDeserializer((EnumDeserializer) deserializer);
        }
        return deserializer;
    }

    @Override
    public JsonDeserializer<?> modifyDeserializer(DeserializationConfig config, 
                                                 BeanDescription beanDesc,
                                                 JsonDeserializer<?> deserializer) {
        Class<?> beanClass = beanDesc.getBeanClass();
        log.info("检查类型: {}", beanClass.getName());

        // 检查类的所有属性
        for (BeanPropertyDefinition prop : beanDesc.findProperties()) {
            Class<?> propertyType = prop.getPrimaryType().getRawClass();
            if (propertyType.isEnum()) {
                log.info("类 {} 中发现枚举属性: {} (类型: {})", 
                    beanClass.getName(), prop.getName(), propertyType.getName());
            }
        }

        return deserializer;
    }
} 