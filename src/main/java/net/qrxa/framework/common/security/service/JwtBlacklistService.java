package net.qrxa.framework.common.security.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.config.redis.manager.GenericCacheManager;
import net.qrxa.framework.properties.QrxaProperties;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * JWT黑名单服务
 * 用于维护已失效或撤销的JWT令牌黑名单
 * 
 * @author qrxa
 * @date 2024/04/03
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtBlacklistService {

    private final GenericCacheManager cacheManager;
    private final QrxaProperties qrxaProperties;
    
    /**
     * 将JWT令牌加入黑名单
     * 令牌会在其原有过期时间之前一直保持在黑名单中
     * 
     * @param token JWT令牌
     * @param expiration 令牌过期时间
     */
    public void addToBlacklist(String token, Date expiration) {
        // 如果黑名单功能未启用，直接返回
        if (!qrxaProperties.getJwt().getBlacklist().getEnabled()) {
            log.debug("JWT黑名单功能未启用");
            return;
        }
        
        // 计算剩余有效时间
        long remainingTime = expiration.getTime() - System.currentTimeMillis();
        if (remainingTime > 0) {
            // 获取黑名单前缀
            String prefix = qrxaProperties.getJwt().getBlacklist().getKeyPrefix();
            // 生成黑名单键
            String key = prefix + token;
            // 将令牌加入Redis，设置过期时间与令牌剩余有效期相同
            cacheManager.set(key, "1", (int) (remainingTime / 1000), TimeUnit.SECONDS);
            log.info("JWT令牌已加入黑名单，剩余有效期: {}ms", remainingTime);
        }
    }
    
    /**
     * 检查JWT令牌是否在黑名单中
     * 
     * @param token JWT令牌
     * @return 如果令牌在黑名单中返回true，否则返回false
     */
    public boolean isBlacklisted(String token) {
        // 如果黑名单功能未启用，直接返回false
        if (!qrxaProperties.getJwt().getBlacklist().getEnabled()) {
            return false;
        }
        
        // 获取黑名单前缀
        String prefix = qrxaProperties.getJwt().getBlacklist().getKeyPrefix();
        // 生成黑名单键
        String key = prefix + token;
        // 检查键是否存在于Redis中
        return cacheManager.hasKey(key);
    }
} 