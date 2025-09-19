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
     * 安全配置
     */
    private Security security;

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
        private Blacklist blacklist;
        
        @Data
        public static class Blacklist {
            /**
             * 是否启用黑名单
             */
            private Boolean enabled;
            
            /**
             * 黑名单前缀
             */
            private String keyPrefix;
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
        
    }

}
