package net.qrxa.framework.common.annotation;

import net.qrxa.framework.common.annotation.aspectj.ValidDataFieldValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 数据字段验证注解
 * 用于验证数据字段的组件类型、选项和默认值之间的业务规则
 * <p>
 * 验证规则：
 * 1. 如果组件类型是 SELECT，则 options 不能为空
 * 2. 如果 defaultValue 不为空，则必须是 options 中的某个值
 *
 * @author qrxa
 */
@Documented
@Constraint(validatedBy = ValidDataFieldValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDataField {

    /**
     * 错误消息
     */
    String message() default "数据字段配置不符合规则";

    /**
     * 验证组
     */
    Class<?>[] groups() default {};

    /**
     * 负载
     */
    Class<? extends Payload>[] payload() default {};
}

