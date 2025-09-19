package net.qrxa.framework.common.verification.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.utils.IpUtils;
import net.qrxa.framework.common.utils.RedisCache;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.common.verification.properties.VerificationProperties;
import net.qrxa.model.request.VerificationCodeRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

/**
 * 验证码安全切面
 * 统一处理所有验证码发送的安全检查
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class VerificationSecurityAspect {

    private final RedisCache redisCache;
    private final VerificationProperties properties;

    /**
     * 拦截所有验证码发送方法，执行安全检查
     * 适配新的接口架构，拦截 CodeSendingService.sendCode() 方法
     */
    @Around("execution(* net.qrxa.framework.common.verification.service.base.CodeSendingService.sendCode(..))")
    public Object checkSecurity(ProceedingJoinPoint point) throws Throwable {
        Object[] args = point.getArgs();
        VerificationCodeRequest request = (VerificationCodeRequest) args[0];

        log.debug("开始验证码安全检查，账号：{}", request.getAccount());

        // 1. 执行黑名单检查
        checkBlacklist(request.getAccount());

        // 2. 执行频率限制检查
        checkRateLimit(request.getAccount());

        log.debug("验证码安全检查通过，账号：{}", request.getAccount());

        // 执行原方法
        return point.proceed();
    }

    /**
     * 检查黑名单
     *
     * @param account 账号（邮箱或手机号）
     */
    private void checkBlacklist(String account) {
        // 检查邮箱/手机号黑名单
        String accountKey = "blacklist:account:" + account;
        Boolean isAccountBlacklisted = redisCache.getCacheObject(accountKey);
        ServiceAssert.isFalse(Boolean.TRUE.equals(isAccountBlacklisted),
                String.format("账号[%s]已被加入黑名单", account));

        // 检查IP黑名单
        String clientIp = getClientIp();
        if (clientIp != null) {
            String ipKey = "blacklist:ip:" + clientIp;
            Boolean isIpBlacklisted = redisCache.getCacheObject(ipKey);
            ServiceAssert.isFalse(Boolean.TRUE.equals(isIpBlacklisted),
                    String.format("IP[%s]已被加入黑名单", clientIp));
        }
    }

    /**
     * 检查频率限制
     *
     * @param account 账号（邮箱或手机号）
     */
    private void checkRateLimit(String account) {
        int hourlyLimit = properties.getSecurity().getHourlyLimit();

        // 检查账号维度的频率限制
        String accountKey = "rate_limit:account:" + account;
        Integer accountCount = redisCache.getCacheObject(accountKey);

        if (accountCount == null) {
            // 第一次发送，设置计数为1，过期时间1小时
            redisCache.setCacheObject(accountKey, 1, 1, TimeUnit.HOURS);
        } else if (accountCount >= hourlyLimit) {
            throw new ServiceException(String.format("发送频率过高，每小时最多发送%d次，请稍后再试", hourlyLimit));
        } else {
            // 增加计数
            redisCache.setCacheObject(accountKey, accountCount + 1, 1, TimeUnit.HOURS);
        }

        // 检查IP维度的频率限制（限制更宽松，防止同一IP下多用户受影响）
        String clientIp = getClientIp();
        if (clientIp != null) {
            String ipKey = "rate_limit:ip:" + clientIp;
            Integer ipCount = redisCache.getCacheObject(ipKey);
            int ipHourlyLimit = hourlyLimit * 5; // IP限制是账号限制的5倍

            if (ipCount == null) {
                redisCache.setCacheObject(ipKey, 1, 1, TimeUnit.HOURS);
            } else if (ipCount >= ipHourlyLimit) {
                throw new ServiceException("该IP发送频率过高，请稍后再试");
            } else {
                redisCache.setCacheObject(ipKey, ipCount + 1, 1, TimeUnit.HOURS);
            }
        }
    }

    /**
     * 获取客户端IP地址
     *
     * @return 客户端IP地址，获取失败返回null
     */
    private String getClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                return IpUtils.getIpAddr(attributes.getRequest());
            }
        } catch (Exception e) {
            log.warn("获取客户端IP地址失败: {}", e.getMessage());
        }
        return null;
    }
}
