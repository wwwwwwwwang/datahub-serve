package net.qrxa.framework.common.verification.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.utils.RedisCache;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.common.verification.service.CodeVerificationService;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 短信验证码服务实现
 * 提供短信验证码生成、验证和删除功能
 * 
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Service("smsVerificationService")
@RequiredArgsConstructor
public class SmsVerificationService implements CodeVerificationService {
    
    private final RedisCache redisCache;
    
    private static final Random RANDOM = new Random();
    
    @Override
    public VerificationCodeResponse generateCaptcha() {
        // 短信验证码不支持图形验证码生成
        log.warn("短信验证码服务不支持生成图形验证码");
        throw new UnsupportedOperationException("短信验证码服务不支持生成图形验证码");
    }
    
    @Override
    public void sendCode(VerificationCodeRequest request) {
        // 参数校验
        ServiceAssert.hasText(request.getAccount(), "手机号不能为空");
        ServiceAssert.notNull(request.getAction(), "验证码动作不能为空");
        
        // 生成验证码
        String code = generateCode(request.getAccount());
        
        // TODO: 实现短信发送服务
        log.info("向手机号[{}]发送了短信验证码：{}，操作：{}", 
                request.getAccount(), code, request.getAction().getDesc());
    }
    
    @Override
    public boolean verifyCode(String account, String code, VerificationCodeType type) {
        // 参数校验
        ServiceAssert.hasText(account, "手机号不能为空");
        ServiceAssert.hasText(code, "验证码不能为空");
        
        if (type != VerificationCodeType.SMS) {
            log.warn("验证码类型不匹配，期望SMS，实际：{}", type);
            return false;
        }

        String key = SystemConstants.VerificationCode.SMS_PREFIX + account;
        String savedCode = redisCache.getCacheObject(key);
        
        return savedCode != null && savedCode.equals(code);
    }
    
    @Override
    public void removeCode(String account, VerificationCodeType type) {
        // 参数校验
        ServiceAssert.hasText(account, "手机号不能为空");
        
        if (type != VerificationCodeType.SMS) {
            log.warn("验证码类型不匹配，期望SMS，实际：{}", type);
            return;
        }

        String key = SystemConstants.VerificationCode.SMS_PREFIX + account;
        redisCache.deleteObject(key);
    }
    
    @Override
    public VerificationCodeType getType() {
        return VerificationCodeType.SMS;
    }
    
    /**
     * 生成验证码
     * 
     * @param phone 手机号
     * @return 生成的验证码
     */
    private String generateCode(String phone) {
        // 参数校验
        ServiceAssert.hasText(phone, "手机号不能为空");
        
        // 生成验证码
        String code = createRandomCode();
        
        // 将验证码存入Redis，设置过期时间
        String key = SystemConstants.VerificationCode.SMS_PREFIX + phone;
        redisCache.setCacheObject(key, code, SystemConstants.VerificationCode.CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        
        // TODO: 接入实际短信发送服务
        log.info("向手机号[{}]生成验证码：{}", phone, code);
        
        return code;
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