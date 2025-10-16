package net.qrxa.framework.common.annotation.aspectj;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.annotation.ValidDataField;
import net.qrxa.model.dto.FieldOption;
import net.qrxa.model.enums.ComponentType;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;

/**
 * 数据字段验证器
 * 验证数据字段的组件类型、选项和默认值之间的业务规则
 *
 * @author qrxa
 */
@Slf4j
public class ValidDataFieldValidator implements ConstraintValidator<ValidDataField, Object> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void initialize(ValidDataField constraintAnnotation) {
        // 初始化方法，无需特殊处理
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (Objects.isNull(value)) {
            return true;
        }

        try {
            // 通过反射获取字段值
            ComponentType component = getFieldValue(value, "getComponent", ComponentType.class);
            String options = getFieldValue(value, "getOptions", String.class);
            String defaultValue = getFieldValue(value, "getDefaultValue", String.class);

            // 如果组件类型不是 SELECT，跳过验证
            if (!ComponentType.SELECT.equals(component)) {
                return true;
            }

            // 验证规则1：如果组件类型是 SELECT，options 不能为空
            if (Objects.isNull(options) || options.trim().isEmpty()) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("下拉选择框组件的可选项不能为空")
                        .addPropertyNode("options")
                        .addConstraintViolation();
                return false;
            }

            // 解析 options
            List<FieldOption> optionList;
            try {
                optionList = OBJECT_MAPPER.readValue(options, new TypeReference<List<FieldOption>>() {
                });
            } catch (Exception e) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("可选项格式不正确，必须是有效的 JSON 数组")
                        .addPropertyNode("options")
                        .addConstraintViolation();
                return false;
            }

            // 验证 options 不为空列表
            if (optionList == null || optionList.isEmpty()) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("下拉选择框组件至少需要一个可选项")
                        .addPropertyNode("options")
                        .addConstraintViolation();
                return false;
            }

            // 验证规则2：如果 defaultValue 不为空，必须是 options 中的值
            if (Objects.nonNull(defaultValue) && !defaultValue.trim().isEmpty()) {
                boolean found = optionList.stream()
                        .anyMatch(option -> defaultValue.equals(option.getValue()));

                if (!found) {
                    context.disableDefaultConstraintViolation();
                    context.buildConstraintViolationWithTemplate("默认值必须是可选项中的某个值")
                            .addPropertyNode("defaultValue")
                            .addConstraintViolation();
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            log.error("数据字段验证失败", e);
            return false;
        }
    }

    /**
     * 通过反射获取字段值
     *
     * @param obj        对象
     * @param methodName getter 方法名
     * @param returnType 返回类型
     * @param <T>        类型参数
     * @return 字段值
     */
    @SuppressWarnings("unchecked")
    private <T> T getFieldValue(Object obj, String methodName, Class<T> returnType) {
        try {
            Method method = obj.getClass().getMethod(methodName);
            return (T) method.invoke(obj);
        } catch (Exception e) {
            log.error("获取字段值失败: {}", methodName, e);
            return null;
        }
    }
}

