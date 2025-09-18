package net.qrxa.framework.common.verification;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.utils.RedisCache;
import net.qrxa.framework.common.verification.aspect.VerificationSecurityAspect;
import net.qrxa.framework.common.verification.aspect.VerifyCodeAspect;
import net.qrxa.framework.common.verification.properties.VerificationProperties;
import net.qrxa.framework.common.verification.service.impl.CaptchaVerificationService;
import net.qrxa.framework.common.verification.service.impl.EmailVerificationService;
import net.qrxa.framework.common.verification.service.impl.SmsVerificationService;
import net.qrxa.framework.config.email.handler.EmailSender;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 验证码自动配置
 * 统一管理验证码相关的Bean配置，包括各种验证码服务和安全切面
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Configuration
@EnableConfigurationProperties({VerificationProperties.class})
@EnableAspectJAutoProxy  // 启用AspectJ切面支持
@RequiredArgsConstructor
public class VerificationAutoConfiguration {

    private final VerificationProperties properties;
    private final RedisCache redisCache;

    /**
     * 验证码安全切面
     * 统一处理黑名单检查和频率限制
     */
    @Bean
    public VerificationSecurityAspect verificationSecurityAspect() {
        return new VerificationSecurityAspect(redisCache, properties);
    }

    /**
     * 验证码校验切面
     * 处理@VerifyCode注解的自动校验
     */
    @Bean
    public VerifyCodeAspect verifyCodeAspect(
            CaptchaVerificationService captchaService,
            EmailVerificationService emailService,
            SmsVerificationService smsService) {
        return new VerifyCodeAspect(captchaService, emailService, smsService);
    }

    /**
     * 图形验证码服务
     */
    @Bean
    public CaptchaVerificationService captchaVerificationService() {
        return new CaptchaVerificationService(properties, redisCache);
    }

    /**
     * 邮箱验证码服务
     */
    @Bean
    public EmailVerificationService emailVerificationService(EmailSender emailSender) {
        return new EmailVerificationService(redisCache, emailSender);
    }

    /**
     * 短信验证码服务
     */
    @Bean
    public SmsVerificationService smsVerificationService() {
        return new SmsVerificationService(redisCache);
    }

}
