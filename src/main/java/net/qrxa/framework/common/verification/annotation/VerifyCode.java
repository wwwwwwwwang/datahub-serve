package net.qrxa.framework.common.verification.annotation;

import net.qrxa.model.enums.VerificationCodeType;

import java.lang.annotation.*;

/**
 * 验证码校验注解
 * 用于方法级别的验证码自动校验和清理
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface VerifyCode {

    /**
     * 验证码类型
     *
     * @return 验证码类型枚举
     */
    VerificationCodeType type();

    /**
     * 账号字段名（在请求参数中的字段名）
     * 对于邮箱验证码，通常是 "email"
     * 对于图形验证码，通常是 "captchaKey"
     *
     * @return 账号字段名
     */
    String accountField() default "account";

    /**
     * 验证码字段名（在请求参数中的字段名）
     * 通常是 "code" 或 "captcha"
     *
     * @return 验证码字段名
     */
    String codeField() default "code";

    /**
     * 验证成功后是否自动删除验证码
     *
     * @return true表示自动删除，false表示保留
     */
    boolean autoRemove() default true;

    /**
     * 自定义错误消息
     *
     * @return 验证失败时的错误消息
     */
    String message() default "验证码错误或已过期";
}
