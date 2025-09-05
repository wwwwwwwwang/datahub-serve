package net.qrxa.framework.common.verification.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.verification.CodeVerificationService;
import net.qrxa.framework.common.verification.VerificationFactory;
import net.qrxa.framework.common.verification.VerificationServiceManager;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;
import org.springframework.stereotype.Service;

/**
 * 验证码服务管理器实现
 * 协调和管理不同类型的验证码服务，提供统一的访问点
 * 
 * @author qrxa
 * @date 2024/04/02
 */
@Slf4j
@Service("verificationServiceManager")
@RequiredArgsConstructor
public class VerificationServiceManagerImpl implements VerificationServiceManager {
    
    private final VerificationFactory verificationFactory;
    
    @Override
    public VerificationCodeResponse generateCaptcha() {
        // 使用CaptchaVerificationService生成验证码
        CodeVerificationService captchaService = getService(VerificationCodeType.CAPTCHA);
        
        if (captchaService == null) {
            log.error("未找到图形验证码服务");
            throw new RuntimeException("未找到图形验证码服务");
        }
        
        return captchaService.generateCaptcha();
    }
    
    @Override
    public void sendCode(VerificationCodeRequest request) {
        // 根据类型获取对应的验证码服务
        VerificationCodeType type = request.getType();
        log.info("使用服务类型: {}", type.getDesc());
        
        CodeVerificationService service = getService(type);
        if (service == null) {
            log.error("未找到服务类型: {}", type.getDesc());
            throw new RuntimeException("未找到验证码服务：" + type.getDesc());
        }
        
        service.sendCode(request);
    }
    
    @Override
    public boolean verifyCode(String account, String code, VerificationCodeType type) {
        // 根据类型获取对应的验证码服务
        CodeVerificationService service = getService(type);
        
        if (service == null) {
            log.error("未找到服务类型: {}", type.getDesc());
            return false;
        }
        
        return service.verifyCode(account, code, type);
    }
    
    @Override
    public void removeCode(String account, VerificationCodeType type) {
        // 根据类型获取对应的验证码服务
        CodeVerificationService service = getService(type);
        
        if (service == null) {
            log.error("未找到服务类型: {}", type.getDesc());
            return;
        }
        
        service.removeCode(account, type);
    }
    
    @Override
    public CodeVerificationService getService(VerificationCodeType type) {
        return verificationFactory.getService(type);
    }
} 