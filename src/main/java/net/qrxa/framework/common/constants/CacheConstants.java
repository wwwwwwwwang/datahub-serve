package net.qrxa.framework.common.constants;

/**
 * @ClassName CacheConstants
 * @Desc 缓存常量
 * @Date 2025/1/7 18:29
 * @Version 1.0
 **/
public class CacheConstants {
    /**
     * 系统信息缓存过期时间（分钟）
     */
    public static final Integer SYSTEM_INFO_CACHE_TIMEOUT = 10; // 缓存过期时间（分钟）

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";
}