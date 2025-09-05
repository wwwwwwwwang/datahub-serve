package net.qrxa.framework.config.email.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.properties.QrxaProperties;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.TimeUnit;

/**
 * 邮件黑名单服务实现类
 */
@Slf4j
public class EmailBlacklistHandler{

    private StringRedisTemplate redisTemplate;
    private QrxaProperties.Email.Blacklist blacklistConfig;

    public EmailBlacklistHandler(StringRedisTemplate redisTemplate,
                                QrxaProperties.Email.Blacklist blacklistConfig) {
        this.redisTemplate = redisTemplate;
        this.blacklistConfig = blacklistConfig;
    }

    private static final String BLACKLIST_KEY = "email:blacklist:";
    private static final String FAILURE_COUNT_KEY = "email:failure:count:";
    private static final String FAILURE_TIME_KEY = "email:failure:time:";
    private static final long BLOCK_DURATION = 24 * 60 * 60; // 24小时
    
    public boolean isBlacklisted(String email) {
        // 检查配置的黑名单
        if (blacklistConfig.getEmails().contains(email)) {
            return true;
        }
        
        // 检查域名黑名单
        String domain = email.substring(email.indexOf("@") + 1);
        if (blacklistConfig.getDomains().contains(domain)) {
            return true;
        }
        
        // 检查Redis中的动态黑名单
        String key = BLACKLIST_KEY + email;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void addToBlacklist(String email, String reason) {
        String key = BLACKLIST_KEY + email;
        redisTemplate.opsForValue().set(key, reason, BLOCK_DURATION, TimeUnit.SECONDS);
        log.info("添加邮箱[{}]到黑名单,原因:{}", email, reason);
    }

    public void removeFromBlacklist(String email) {
        String key = BLACKLIST_KEY + email;
        redisTemplate.delete(key);
        // 同时清除失败记录
        redisTemplate.delete(FAILURE_COUNT_KEY + email);
        redisTemplate.delete(FAILURE_TIME_KEY + email);
        log.info("从黑名单中移除邮箱[{}]", email);
    }

    public void recordFailure(String email) {
        if (!blacklistConfig.getEnableAutoBlock()) {
            return;
        }

        String countKey = FAILURE_COUNT_KEY + email;
        String timeKey = FAILURE_TIME_KEY + email;
        long now = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC);

        // 记录失败时间
        redisTemplate.opsForValue().set(timeKey, String.valueOf(now), 24, TimeUnit.HOURS);
        
        // 增加失败计数
        Long count = redisTemplate.opsForValue().increment(countKey);
        if (count == 1) {
            // 第一次失败,设置24小时过期
            redisTemplate.expire(countKey, 24, TimeUnit.HOURS);
        }
        
        // 检查是否达到自动封禁阈值
        if (count != null && count >= blacklistConfig.getFailureThreshold()) {
            addToBlacklist(email, "24小时内发送失败次数过多");
            // 清除失败记录
            redisTemplate.delete(countKey);
            redisTemplate.delete(timeKey);
        }
    }

    public long getUnblockTimeRemaining(String email) {
        String key = BLACKLIST_KEY + email;
        Long expireTime = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        return expireTime != null && expireTime > 0 ? expireTime : 0;
    }
} 