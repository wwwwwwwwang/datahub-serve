package net.qrxa.framework.common.annotation;

import net.qrxa.framework.common.annotation.aspectj.MaxImageCountValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 图片数量限制验证注解
 * 用于验证逗号分隔的图片路径字符串中图片数量不超过指定值
 *
 * @author DataHub Team
 * @date 2024/01/01
 */
@Documented
@Constraint(validatedBy = MaxImageCountValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface MaxImageCount {

    /**
     * 错误消息
     */
    String message() default "图片数量不能超过{value}张";

    /**
     * 验证组
     */
    Class<?>[] groups() default {};

    /**
     * 负载
     */
    Class<? extends Payload>[] payload() default {};

    /**
     * 最大图片数量
     */
    int value() default 9;
}
