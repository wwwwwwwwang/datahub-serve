package net.qrxa.framework.common.cache.service;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.config.redis.manager.GenericCacheManager;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 资源版本管理类
 * 
 * 设计思路：
 * 1. 使用Redis存储全局版本号，确保分布式环境下的一致性
 * 2. 采用UUID作为版本号，保证唯一性和随机性
 * 3. 设置合理的过期时间，避免版本号永久占用Redis空间
 * 4. 提供版本比对机制，支持缓存一致性检查
 * 
 * 主要功能：
 * 1. 版本号的创建和更新
 * 2. 版本号的比对和验证
 * 3. 分布式环境下的缓存一致性保证
 * 
 * @date 2024/01/01
 */
@Component
@RequiredArgsConstructor
public class ResourceVersion {
    
    /**
     * Redis中存储版本号的键名
     * 格式：resource:version
     * 使用冒号分隔不同层级，符合Redis键名规范
     */
    private static final String VERSION_KEY = "resource:version";

    /**
     * 版本号的默认过期时间（天）
     * 设置较长的过期时间，避免频繁更新
     */
    private static final int VERSION_EXPIRE_DAYS = 7;
    
    /**
     * Redis缓存操作工具类
     * 通过构造器注入，用于操作Redis中的版本号
     */
    private final GenericCacheManager cacheManager;
    
    /**
     * 检查当前版本是否是最新版本
     * 
     * 实现思路：
     * 1. 从Redis获取最新版本号
     * 2. 与传入的当前版本号进行比对
     * 3. 如果版本号相同，说明是最新版本
     * 
     * 注意事项：
     * 1. 需要处理currentVersion为null的情况
     * 2. 使用equals而不是==进行字符串比较
     *
     * @param currentVersion 当前版本号，可能为null
     * @return 如果是最新版本返回true，否则返回false
     */
    public boolean isLatestVersion(String currentVersion) {
        String latestVersion = cacheManager.get(VERSION_KEY);
        return Objects.nonNull(currentVersion) && currentVersion.equals(latestVersion);
    }
    
    /**
     * 更新版本号
     * 
     * 实现思路：
     * 1. 生成新的UUID作为版本号
     * 2. 将新版本号保存到Redis
     * 3. 设置合理的过期时间
     * 
     * 特点：
     * 1. UUID确保版本号的唯一性
     * 2. 设置过期时间避免Redis空间浪费
     * 3. 返回新版本号供调用者使用
     *
     * @return 新生成的版本号
     */
    public String updateVersion() {
        String newVersion = UUID.randomUUID().toString();
        // 设置版本号，同时指定过期时间
        cacheManager.set(VERSION_KEY, newVersion, VERSION_EXPIRE_DAYS, TimeUnit.DAYS);
        return newVersion;
    }
    
    /**
     * 获取当前最新版本号
     * 
     * 实现思路：
     * 1. 尝试从Redis获取现有版本号
     * 2. 如果不存在，则生成新的版本号
     * 
     * 使用场景：
     * 1. 系统初始化时获取版本号
     * 2. 需要获取当前版本号进行比对时
     * 
     * @return 当前版本号，如果不存在则生成新的版本号
     */
    public String getCurrentVersion() {
        String version = cacheManager.get(VERSION_KEY);
        if (Objects.isNull(version)) {
            version = updateVersion();
        }
        return version;
    }
} 