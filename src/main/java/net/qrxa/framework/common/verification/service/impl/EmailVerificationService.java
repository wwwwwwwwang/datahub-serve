package net.qrxa.framework.common.verification.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.utils.RedisCache;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.common.verification.service.CodeVerificationService;
import net.qrxa.framework.config.email.handler.EmailSender;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 邮箱验证码服务实现
 * 基于VerificationCodeService，提供符合统一接口的邮箱验证码服务
 *
 * 注意：安全检查（黑名单、频率限制）由VerificationSecurityAspect切面自动处理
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

            // 注意：安全检查（黑名单、频率限制）由VerificationSecurityAspect切面自动处理

            // 生成验证码
            String code = generateCode(request.getAccount());

            // 发送验证码
            emailSender.sendVerificationCodeSync(request.getAccount(), code, request.getAction());

            // 记录成功日志
            log.info("向邮箱[{}]发送验证码成功，类型: {}, 操作: {}, 验证码: {}",
                    request.getAccount(), request.getType(), request.getAction(), code);
            
        } catch (ServiceException e) {
            // 对于已经是具体业务异常的情况，直接传递
            log.error("发送邮箱验证码失败：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            // 对于其他未知异常，使用通用错误信息
            log.error("发送邮箱验证码失败，邮箱: {}, 操作: {}", request.getAccount(), request.getAction(), e);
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
        return SystemConstants.VerificationCode.EMAIL_PREFIX + email;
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

}