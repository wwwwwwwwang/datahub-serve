package net.qrxa.framework.common.verification.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 验证码配置
 */
@Data
@ConfigurationProperties(prefix = "qrxa.verification")
public class VerificationProperties {
    
    /**
     * 图形验证码配置
     */
    private CaptchaProperties captcha = new CaptchaProperties();
    
    /**
     * 邮箱验证码配置
     */
    private EmailProperties email = new EmailProperties();
    
    /**
     * 短信验证码配置
     */
    private SmsProperties sms = new SmsProperties();
    
    /**
     * 安全配置
     */
    private SecurityProperties security = new SecurityProperties();
    
    @Data
    public static class CaptchaProperties {
        private int length = 4;
        private int expiration = 5;
        private String type = "math";
        private int width = 160;
        private int height = 60;
        private int interferenceCount = 20;
        private int fontSize = 40;
    }
    
    @Data
    public static class EmailProperties {
        private int length = 6;
        private int expiration = 10;
        private String template = "verification-code";
        private String subjectPrefix = "验证码";
    }
    
    @Data
    public static class SmsProperties {
        private int length = 6;
        private int expiration = 5;
        private String provider = "mock";
    }
    
    @Data
    public static class SecurityProperties {
        /**
         * 最大尝试次数
         */
        private int maxAttempts = 5;

        /**
         * 锁定时长(分钟)
         */
        private int lockDuration = 30;

        /**
         * 是否校验IP地址
         */
        private boolean ipVerify = true;

        /**
         * 是否启用渐进式延迟
         */
        private boolean progressiveDelay = true;

        /**
         * 每小时验证码发送限制
         * 用于防止恶意用户频繁申请验证码
         */
        private int hourlyLimit = 10;
    }
} 