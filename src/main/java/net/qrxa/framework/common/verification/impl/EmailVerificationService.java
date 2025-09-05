package net.qrxa.framework.common.verification.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.utils.IpUtils;
import net.qrxa.framework.common.utils.RedisCache;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.common.verification.CodeVerificationService;
import net.qrxa.framework.config.email.handler.EmailSender;
import net.qrxa.model.enums.BlacklistTypeEnum;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;
import net.qrxa.service.EmailBlacklistService;
import net.qrxa.service.EmailLimitService;
import net.qrxa.service.EmailRecordService;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 邮箱验证码服务实现
 * 基于VerificationCodeService，提供符合统一接口的邮箱验证码服务
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Service("emailVerificationService")
@RequiredArgsConstructor
public class EmailVerificationService implements CodeVerificationService {

    private final RedisCache redisCache;
    private final EmailSender emailSender;
    private final EmailLimitService emailLimitService;
    private final EmailRecordService emailRecordService;
    private final EmailBlacklistService emailBlacklistService;

    private static final Random RANDOM = new Random();

    @Override
    public VerificationCodeResponse generateCaptcha() {
        // 邮箱验证码不支持图形验证码生成
        log.warn("邮箱验证码服务不支持生成图形验证码");
        throw new UnsupportedOperationException("邮箱验证码服务不支持生成图形验证码");
    }

    @Override
    public void sendCode(VerificationCodeRequest request) {
        try {
            // 参数校验
            ServiceAssert.hasText(request.getAccount(), "邮箱不能为空");
            ServiceAssert.notNull(request.getAction(), "验证码动作不能为空");

            // 检查是否在黑名单中
            ServiceAssert.isFalse(
                emailBlacklistService.isBlacklisted(BlacklistTypeEnum.EMAIL, request.getAccount()),
                String.format("邮箱[%s]已被加入黑名单", request.getAccount())
            );

            // 检查是否超过发送限制 - 直接使用新方法，它会抛出包含详细信息的异常
            // 获取邮件限制配置并进行检查
            emailLimitService.checkSendLimit(request.getAccount());

            // 生成验证码
            String code = generateCode(request.getAccount());

            // 获取客户端IP地址
            String clientIp = getClientIp();

            boolean success = false;
            String errorMsg = null;
            try {
                // 发送验证码
                emailSender.sendVerificationCodeSync(request.getAccount(), code, request.getAction());
                success = true;
            } catch (Exception e) {
                // 捕获发送异常
                success = false;
                errorMsg = e.getMessage();
                // 重新抛出异常，让上层处理
                throw e;
            } finally {
                // 无论发送成功还是失败，都记录发送记录
                emailRecordService.recordEmailSend(
                    request.getAccount(),
                    "验证码邮件",
                    "您的验证码是：" + code,
                    success,
                    errorMsg,
                    clientIp
                );
            }

            // 记录日志
            log.info("向邮箱[{}]发送验证码成功，类型: {}, 操作: {}",
                    request.getAccount(), request.getType(), request.getAction());
        } catch (ServiceException e) {
            // 对于已经是具体业务异常的情况，直接传递，保留原始错误信息
            log.error("发送邮箱验证码失败：{}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            // 对于其他未知异常，使用通用错误信息
            log.error("发送邮箱验证码失败：", e);
            throw new ServiceException("发送验证码失败", e);
        }
    }

    @Override
    public boolean verifyCode(String account, String code, VerificationCodeType type) {
        // 参数校验
        ServiceAssert.hasText(account, "邮箱不能为空");
        ServiceAssert.hasText(code, "验证码不能为空");

        if (type != VerificationCodeType.EMAIL) {
            log.warn("验证码类型不匹配，期望EMAIL，实际：{}", type);
            return false;
        }

        String key = generateKey(account);
        String savedCode = redisCache.getCacheObject(key);

        return savedCode != null && savedCode.equals(code);
    }

    @Override
    public void removeCode(String account, VerificationCodeType type) {
        // 参数校验
        ServiceAssert.hasText(account, "邮箱不能为空");

        if (type != VerificationCodeType.EMAIL) {
            log.warn("验证码类型不匹配，期望EMAIL，实际：{}", type);
            return;
        }

        String key = generateKey(account);
        redisCache.deleteObject(key);
    }

    @Override
    public VerificationCodeType getType() {
        return VerificationCodeType.EMAIL;
    }

    /**
     * 生成验证码
     *
     * @param email 邮箱地址
     * @return 生成的验证码
     */
    private String generateCode(String email) {
        // 参数校验
        ServiceAssert.hasText(email, "邮箱不能为空");

        // 生成验证码
        String code = createRandomCode();

        // 将验证码存入Redis，设置过期时间
        String key = generateKey(email);
        redisCache.setCacheObject(key, code, SystemConstants.VerificationCode.CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        return code;
    }

    /**
     * 生成Redis key
     *
     * @param email 邮箱
     * @return Redis key
     */
    private String generateKey(String email) {
        return SystemConstants.VerificationCode.CODE_PREFIX + "EMAIL:" + email;
    }

    /**
     * 生成随机验证码
     *
     * @return 生成的验证码
     */
    private String createRandomCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < SystemConstants.VerificationCode.CODE_LENGTH; i++) {
            code.append(RANDOM.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 获取当前请求的客户端IP地址
     *
     * @return 客户端IP地址，如果获取不到则返回服务器IP
     */
    private String getClientIp() {
        try {
            // 通过Spring获取当前请求上下文
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                // 使用IpUtils工具类获取客户端IP
                return IpUtils.getIpAddr(attributes.getRequest());
            }
        } catch (Exception e) {
            log.warn("获取客户端IP地址失败: {}", e.getMessage());
        }

        // 无法获取客户端IP（可能是系统内部调用），返回服务器IP
        return IpUtils.getHostIp();
    }
}