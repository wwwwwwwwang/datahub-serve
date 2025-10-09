package net.qrxa.framework.common.annotation;

import net.qrxa.framework.common.annotation.aspectj.VersionFormatValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

/**
 * 版本号格式校验注解
 * 支持 x.y 格式的版本号校验
 *
 * @date 2024/01/01
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = VersionFormatValidator.class)
@Documented
public @interface VersionFormat {

    String message() default "版本号格式不正确，应为x.y格式（如：1.0, 2.1）";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
