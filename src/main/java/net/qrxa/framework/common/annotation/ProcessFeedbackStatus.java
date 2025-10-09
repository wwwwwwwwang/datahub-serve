package net.qrxa.framework.common.annotation;

import net.qrxa.framework.common.annotation.aspectj.ProcessFeedbackStatusValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 处理反馈状态验证注解
 * 用于验证处理反馈时状态只能是已解决或已忽略
 *
 * @author DataHub Team
 * @date 2024/01/01
 */
@Documented
@Constraint(validatedBy = ProcessFeedbackStatusValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ProcessFeedbackStatus {

    /**
     * 错误消息
     */
    String message() default "处理反馈时状态只能设置为已解决或已忽略";

    /**
     * 验证组
     */
    Class<?>[] groups() default {};

    /**
     * 负载
     */
    Class<? extends Payload>[] payload() default {};
}

