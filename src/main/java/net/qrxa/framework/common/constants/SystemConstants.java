package net.qrxa.framework.common.constants;

/**
 * 系统常量
 * 统一管理系统中使用的常量值
 * 
 * @date 2024/01/01
 */
public interface SystemConstants {
    /**
     * 缓存前缀
     * 用于区分不同业务模块的缓存
     */
    String CACHE_PREFIX = "qrxa:cache:";
    /**
     * 系统用户ID
     */
    Long LONG_DEFAULT = -1L;
    /**
     * 逗号分隔符
     */
    String SEPARATOR_COMMA =",";
    /**
     * 角色资源缓存key
     */
    String RESOURCE_ROLES_KEY = "system:resource:roles";

    /**
     * 缓存时间（小时）
     */
    Integer CACHE_DURATION = 24;

    /**
     * 系统用户ID
     */
    Long SYSTEM_USER_ID = 0L;

    /**
     * 超级管理员角色编码
     */
    String ROLE_ADMIN = "sys_admin";

    /**
     * 普通角色编码
     */
    String ROLE_COMMON = "common";
    /**
     * 超级管理员角色ID
     */
    Long ROLE_ADMIN_ID = Long.valueOf(1);

    /**
     * 用户角色编码
     */
    String ROLE_USER = "ROLE_USER";

    /**
     * JWT令牌前缀
     */
    String TOKEN_PREFIX = "Bearer ";

    /**
     * JWT存储权限前缀
     */
    String AUTHORITY_PREFIX = "ROLE_";

    /**
     * 默认密码
     */
    String DEFAULT_PASSWORD = "123456";

    /**
     * 时间格式
     */
    String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    /**
     * 日期格式 以/分隔
     */
    String DATE_FORMAT_SLASH = "yyyy/MM/dd";
    /**
     * 日期格式
     */
    String DATE_FORMAT_DAY = "yyyy-MM-dd";
    /**
     * 日期格式
     */
    String DATE_FORMAT_MONTH = "yyyy-MM";
    /**
     * 日期格式
     */
    String DATE_FORMAT_YEAR = "yyyy";

    /**
     * 验证码相关常量
     */
    interface  VerificationCode{
        /**
         * 图形验证码前缀
         */
        String IMAGE_PREFIX = "verification_code:IMAGE";

        /**
         * 邮件验证码前缀
         */
        String EMAIL_PREFIX = "verification_code:EMAIL:";

        /**
         * 短信验证码前缀
         */
        String SMS_PREFIX = "verification_code:SMS:";

        /**
         * 验证码长度
         */
        int CODE_LENGTH = 6;
        /**
         * 验证码过期时间（分钟）
         */
        int CODE_EXPIRE_MINUTES = 5;

        /**
         * 验证码类型
         */
        String CAPTCHA_PREFIX = "captcha:";

    }

    /**
     * 时间相关常量
     */
    public static class Time {
        /** 一小时的毫秒数 */
        public static final long ONE_HOUR_MILLIS = 3600000L;
        
        /** 一天的毫秒数 */
        public static final long ONE_DAY_MILLIS = 86400000L;
        
        /** 默认黑名单过期时间（24小时） */
        public static final long DEFAULT_BLACKLIST_EXPIRE_MILLIS = ONE_DAY_MILLIS;
        
        /** 默认自动封禁检查时间范围（24小时） */
        public static final long DEFAULT_AUTO_BLOCK_CHECK_RANGE_MILLIS = ONE_DAY_MILLIS;
    }
}