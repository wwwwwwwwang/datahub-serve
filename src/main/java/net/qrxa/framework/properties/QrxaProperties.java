package net.qrxa.framework.properties;

/**
 * @ClassName QrxaProperties
 * @Desc
 * @Date 2025/2/8 11:00
 * @Version 1.0
 **/

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 系统属性配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "qrxa")
public class QrxaProperties {

    /**
     * 系统ID
     */
    private Integer id;

    /**
     * 系统名称
     */
    private String name;

    /**
     * JWT配置
     */
    private Jwt jwt;

    /**
     * 邮件配置
     */
    private Email email;

    /**
     * 安全配置
     */
    private Security security;

    /**
     * 验证码配置
     */
    private Captcha captcha;

    @Data
    @Component
    @ConfigurationProperties(prefix = "qrxa.jwt")
    public static class Jwt {
        /**
         * JWT密钥
         */
        private String secret;

        /**
         * JWT过期时间（基础单位毫秒）
         */
        private Integer expiration;
        
        /**
         * JWT刷新token过期时间（基础单位毫秒）
         */
        private Integer refreshExpiration;
        
        /**
         * JWT黑名单配置
         */
        private Blacklist blacklist = new Blacklist();
        
        @Data
        public static class Blacklist {
            /**
             * 是否启用黑名单
             */
            private Boolean enabled = true;
            
            /**
             * 黑名单前缀
             */
            private String keyPrefix = "jwt:blacklist:";
        }
    }

    @Data
    @Component
    @ConfigurationProperties(prefix = "qrxa.email")
    public static class Email {
        /**
         * 邮件发送限制
         */
        private Limit limit;

        /**
         * 邮件黑名单
         */
        private Blacklist blacklist;

        @Data
        @Component
        @ConfigurationProperties(prefix = "qrxa.email.limit")
        public static class Limit {
            /**
             * 单个邮箱每日最大发送次数
             */
            private Integer maxPerDay;

            /**
             * 单个邮箱每小时最大发送次数
             */
            private Integer maxPerHour;

            /**
             * 两次发送之间的最小间隔（秒）
             */
            private Integer minInterval;
        }

        @Data
        @Component
        @ConfigurationProperties(prefix = "qrxa.email.blacklist")
        public static class Blacklist {
            /**
             * 是否启用自动封禁
             */
            private Boolean enableAutoBlock;

            /**
             * 封禁时间 单位：分钟
             */
            private Integer blockTime;

            /**
             * 触发自动封禁的24小时内发送失败次数
             */
            private Integer failureThreshold;

            /**
             * 黑名单邮箱列表
             */
            private List<String> emails;

            /**
             * 黑名单域名列表
             */
            private List<String> domains;

            /**
             * 黑名单IP列表
             */
            private List<String> ips;
        }
    }

    @Data
    @Component
    @ConfigurationProperties(prefix = "qrxa.security")
    public static class Security {
        /**
         * 不需要认证的路径
         */
        private List<String> ignore;
        
        /**
         * CSRF防护配置
         */
        private Csrf csrf = new Csrf();
        
        /**
         * CORS跨域配置
         */
        private Cors cors = new Cors();
        
        @Data
        public static class Csrf {
            /**
             * 是否启用CSRF防护
             */
            private Boolean enabled = false;
        }
        
        @Data
        public static class Cors {
            /**
             * 是否启用CORS跨域
             */
            private Boolean enabled = true;
            
            /**
             * 允许的来源
             */
            private String allowedOrigins = "*";
            
            /**
             * 允许的HTTP方法
             */
            private String allowedMethods = "GET,POST,PUT,DELETE,OPTIONS";
        }
    }

    @Data
    @Component
    @ConfigurationProperties(prefix = "qrxa.captcha")
    public static class Captcha {
        /**
         * 验证码类型：math（算术）、char（字符）
         */
        private String type = "math";

        /**
         * 验证码有效期（单位：分钟）
         */
        private Integer expiration = 5;

        /**
         * 验证码长度
         */
        private Integer length = 4;

        /**
         * 验证码宽度
         */
        private Integer width = 200;

        /**
         * 验证码高度
         */
        private Integer height = 50;

        /**
         * 字体大小
         */
        private Integer fontSize = 14;

        /**
         * 干扰线数量
         */
        private Integer interferenceCount = 4;
    }
}
