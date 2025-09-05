package net.qrxa.framework.config.email.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.properties.QrxaProperties;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 邮件发送限制服务实现类
 */
@Slf4j
public class EmailLimitHandler{

    private StringRedisTemplate redisTemplate;
    private QrxaProperties.Email.Limit limitConfig;
    private EmailBlacklistHandler blacklistHandler;

    public EmailLimitHandler(StringRedisTemplate redisTemplate,
                            QrxaProperties.Email.Limit limitConfig,
                            EmailBlacklistHandler blacklistHandler) {
        this.redisTemplate = redisTemplate;
        this.limitConfig = limitConfig;
        this.blacklistHandler = blacklistHandler;
    }

    private static final String EMAIL_DAILY_KEY = "email:limit:daily:%s:%s";
    private static final String EMAIL_HOURLY_KEY = "email:limit:hourly:%s:%s";
    private static final String EMAIL_LAST_SENT_KEY = "email:limit:last_sent:%s";
    
    private static final DateTimeFormatter DAILY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter HOURLY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd:HH");

    public boolean canSendEmail(String email) {
        try {
            // 首先检查黑名单
            if (blacklistHandler.isBlacklisted(email)) {
                long remainingTime = blacklistHandler.getUnblockTimeRemaining(email);
                log.warn("邮箱[{}]在黑名单中,剩余解封时间:{}秒", email, remainingTime);
                return false;
            }

            LocalDateTime now = LocalDateTime.now();
            String dailyKey = String.format(EMAIL_DAILY_KEY, email, now.format(DAILY_FORMATTER));
            String hourlyKey = String.format(EMAIL_HOURLY_KEY, email, now.format(HOURLY_FORMATTER));
            String lastSentKey = String.format(EMAIL_LAST_SENT_KEY, email);

            // 检查日发送限制
            String dailyCount = redisTemplate.opsForValue().get(dailyKey);
            if (dailyCount != null && Integer.parseInt(dailyCount) >= limitConfig.getMaxPerDay()) {
                log.warn("邮箱[{}]超过每日发送限制({}/{})", email, dailyCount, limitConfig.getMaxPerDay());
                return false;
            }

            // 检查小时发送限制
            String hourlyCount = redisTemplate.opsForValue().get(hourlyKey);
            if (hourlyCount != null && Integer.parseInt(hourlyCount) >= limitConfig.getMaxPerHour()) {
                log.warn("邮箱[{}]超过每小时发送限制({}/{})", email, hourlyCount, limitConfig.getMaxPerHour());
                return false;
            }

            // 检查最小间隔
            String lastSentTime = redisTemplate.opsForValue().get(lastSentKey);
            if (lastSentTime != null) {
                long lastSent = Long.parseLong(lastSentTime);
                long currentTime = now.toEpochSecond(ZoneOffset.UTC);
                if (currentTime - lastSent < limitConfig.getMinInterval()) {
                    log.warn("邮箱[{}]发送过于频繁，需等待{}秒", email, 
                        limitConfig.getMinInterval() - (currentTime - lastSent));
                    return false;
                }
            }

            return true;
        } catch (Exception e) {
            log.error("检查邮件发送限制时发生错误: {}", e.getMessage(), e);
            return false; // 发生错误时，为安全起见返回false
        }
    }

    public void recordEmailSent(String email) {
        try {
            LocalDateTime now = LocalDateTime.now();
            String dailyKey = String.format(EMAIL_DAILY_KEY, email, now.format(DAILY_FORMATTER));
            String hourlyKey = String.format(EMAIL_HOURLY_KEY, email, now.format(HOURLY_FORMATTER));
            String lastSentKey = String.format(EMAIL_LAST_SENT_KEY, email);

            // 记录每日发送次数
            Long dailyCount = redisTemplate.opsForValue().increment(dailyKey);
            // 设置过期时间为当天结束
            long secondsUntilEndOfDay = LocalDateTime.now()
                    .withHour(23).withMinute(59).withSecond(59)
                    .toEpochSecond(ZoneOffset.UTC) - 
                    now.toEpochSecond(ZoneOffset.UTC);
            redisTemplate.expire(dailyKey, secondsUntilEndOfDay, TimeUnit.SECONDS);

            // 记录每小时发送次数
            Long hourlyCount = redisTemplate.opsForValue().increment(hourlyKey);
            // 设置过期时间为一小时
            redisTemplate.expire(hourlyKey, 1, TimeUnit.HOURS);

            // 记录最后发送时间
            redisTemplate.opsForValue().set(lastSentKey, 
                    String.valueOf(now.toEpochSecond(ZoneOffset.UTC)),
                    limitConfig.getMinInterval() * 2, TimeUnit.SECONDS);

            log.info("记录邮箱[{}]发送次数 - 日发送次数:{}, 小时发送次数:{}", 
                email, dailyCount, hourlyCount);
        } catch (Exception e) {
            log.error("记录邮件发送次数时发生错误: {}", e.getMessage(), e);
            // 这里不抛出异常，因为邮件已经发送，记录失败不应影响业务流程
        }
    }
} 