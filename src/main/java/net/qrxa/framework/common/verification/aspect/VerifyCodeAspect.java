package net.qrxa.framework.common.verification.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.verification.annotation.VerifyCode;
import net.qrxa.framework.common.verification.service.impl.CaptchaVerificationService;
import net.qrxa.framework.common.verification.service.impl.EmailVerificationService;
import net.qrxa.framework.common.verification.service.impl.SmsVerificationService;
import net.qrxa.model.enums.VerificationCodeType;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;

/**
 * 验证码校验切面
 * 自动处理方法上的@VerifyCode注解，执行验证码校验和清理
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class VerifyCodeAspect {

    private final CaptchaVerificationService captchaVerificationService;
    private final EmailVerificationService emailVerificationService;
    private final SmsVerificationService smsVerificationService;

    /**
     * 拦截带有@VerifyCode注解的方法，执行验证码校验
     *
     * @param point      切点
     * @param verifyCode 验证码注解
     * @return 方法执行结果
     * @throws Throwable 方法执行异常
     */
    @Around("@annotation(verifyCode)")
    public Object verifyCode(ProceedingJoinPoint point, VerifyCode verifyCode) throws Throwable {
        Object[] args = point.getArgs();

        log.debug("开始执行验证码校验，类型：{}", verifyCode.type().getDesc());

        try {
            // 从请求参数中提取账号和验证码
            String account = extractFieldValue(args, verifyCode.accountField());
            String code = extractFieldValue(args, verifyCode.codeField());

            // 验证参数
            if (account == null || account.trim().isEmpty()) {
                throw new ServiceException("账号不能为空");
            }
            if (code == null || code.trim().isEmpty()) {
                throw new ServiceException("验证码不能为空");
            }

            // 执行验证
            boolean verified = performVerification(account, code, verifyCode.type());

            if (!verified) {
                log.warn("验证码校验失败，账号：{}，类型：{}", account, verifyCode.type().getDesc());
                throw new ServiceException(verifyCode.message());
            }

            log.debug("验证码校验通过，账号：{}，类型：{}", account, verifyCode.type().getDesc());

            // 执行原方法
            Object result = point.proceed();

            // 验证成功后自动删除验证码
            if (verifyCode.autoRemove()) {
                removeCode(account, verifyCode.type());
                log.debug("验证码已自动清理，账号：{}，类型：{}", account, verifyCode.type().getDesc());
            }

            return result;

        } catch (ServiceException e) {
            // 业务异常直接抛出
            throw e;
        } catch (Exception e) {
            log.error("验证码校验过程中发生异常：", e);
            throw new ServiceException("验证码校验失败");
        }
    }

    /**
     * 执行验证码验证
     *
     * @param account 账号
     * @param code    验证码
     * @param type    验证码类型
     * @return 验证结果
     */
    private boolean performVerification(String account, String code, VerificationCodeType type) {
        if (type == VerificationCodeType.EMAIL) {
            return emailVerificationService.verifyCode(account, code, type);
        } else if (type == VerificationCodeType.CAPTCHA) {
            return captchaVerificationService.verifyCode(account, code, type);
        } else if (type == VerificationCodeType.SMS) {
            return smsVerificationService.verifyCode(account, code, type);
        } else {
            throw new ServiceException("不支持的验证码类型: " + type);
        }
    }

    /**
     * 删除验证码
     *
     * @param account 账号
     * @param type    验证码类型
     */
    private void removeCode(String account, VerificationCodeType type) {
        if (type == VerificationCodeType.EMAIL) {
            emailVerificationService.removeCode(account, type);
        } else if (type == VerificationCodeType.CAPTCHA) {
            captchaVerificationService.removeCode(account, type);
        } else if (type == VerificationCodeType.SMS) {
            smsVerificationService.removeCode(account, type);
        } else {
            throw new ServiceException("不支持的验证码类型: " + type);
        }
    }

    /**
     * 从方法参数中提取指定字段的值
     *
     * @param args      方法参数数组
     * @param fieldName 字段名
     * @return 字段值
     */
    private String extractFieldValue(Object[] args, String fieldName) {
        for (Object arg : args) {
            if (arg != null) {
                try {
                    // 尝试获取字段
                    Field field = findField(arg.getClass(), fieldName);
                    if (field != null) {
                        field.setAccessible(true);
                        Object value = field.get(arg);
                        return value != null ? value.toString() : null;
                    }
                } catch (Exception e) {
                    log.debug("无法从对象 {} 中提取字段 {}：{}", arg.getClass().getSimpleName(), fieldName, e.getMessage());
                }
            }
        }
        throw new ServiceException("未找到请求参数中的字段：" + fieldName);
    }

    /**
     * 查找类中的字段（包括父类）
     *
     * @param clazz     类
     * @param fieldName 字段名
     * @return 字段对象，如果未找到返回null
     */
    private Field findField(Class<?> clazz, String fieldName) {
        Class<?> currentClass = clazz;
        while (currentClass != null && currentClass != Object.class) {
            try {
                return currentClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                // 继续在父类中查找
                currentClass = currentClass.getSuperclass();
            }
        }
        return null;
    }
}
