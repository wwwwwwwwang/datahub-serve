package net.qrxa.framework.common.verification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.utils.RedisCache;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 验证尝试记录服务
 * 用于记录验证码验证失败次数，防止暴力破解
 * 
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationAttemptService {
    
    private final RedisCache redisCache;
    
    private static final String ATTEMPT_PREFIX = "verification_attempt:";
    private static final int MAX_ATTEMPTS = 5;
    private static final int LOCK_TIME_MINUTES = 30;
    
    /**
     * 记录失败尝试
     * 
     * @param identifier 标识符（邮箱、手机号、IP等）
     */
    public void recordFailedAttempt(String identifier) {
        String key = ATTEMPT_PREFIX + identifier;
        Integer attempts = redisCache.getCacheObject(key);
        
        if (attempts == null) {
            attempts = 1;
        } else {
            attempts++;
        }
        
        // 更新失败次数
        redisCache.setCacheObject(key, attempts, LOCK_TIME_MINUTES, TimeUnit.MINUTES);
        
        if (attempts >= MAX_ATTEMPTS) {
            log.warn("标识符[{}]验证失败次数过多，已被锁定{}分钟", identifier, LOCK_TIME_MINUTES);
        }
    }
    
    /**
     * 检查是否被锁定
     * 
     * @param identifier 标识符
     * @return 是否被锁定
     */
    public boolean isBlocked(String identifier) {
        String key = ATTEMPT_PREFIX + identifier;
        Integer attempts = redisCache.getCacheObject(key);
        
        if (attempts != null && attempts >= MAX_ATTEMPTS) {
            // 获取剩余锁定时间
            long remainingTime = redisCache.getExpire(key);
            if (remainingTime > 0) {
                log.info("标识符[{}]已被锁定，剩余解锁时间：{}秒", identifier, remainingTime);
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 清除失败记录
     * 验证成功后调用此方法
     * 
     * @param identifier 标识符
     */
    public void clearAttempts(String identifier) {
        String key = ATTEMPT_PREFIX + identifier;
        redisCache.deleteObject(key);
    }
    
    /**
     * 获取剩余尝试次数
     * 
     * @param identifier 标识符
     * @return 剩余尝试次数
     */
    public int getRemainingAttempts(String identifier) {
        String key = ATTEMPT_PREFIX + identifier;
        Integer attempts = redisCache.getCacheObject(key);
        
        if (attempts == null) {
            return MAX_ATTEMPTS;
        } else {
            return Math.max(0, MAX_ATTEMPTS - attempts);
        }
    }
} 