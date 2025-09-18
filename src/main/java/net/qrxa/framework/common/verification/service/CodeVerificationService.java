package net.qrxa.framework.common.verification.service;

import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;

/**
 * 验证码服务接口
 * 统一抽象不同类型的验证码服务，包括图形验证码、邮箱验证码、短信验证码等
 * 
 * @author qrxa
 * @date 2024/01/01
 */
public interface CodeVerificationService {
    /**
     * 生成图形验证码
     */
    VerificationCodeResponse generateCaptcha();
    
    /**
     * 发送验证码
     */
    void sendCode(VerificationCodeRequest request);
    
    /**
     * 验证验证码
     */
    boolean verifyCode(String account, String code, VerificationCodeType type);
    
    /**
     * 删除验证码
     */
    void removeCode(String account, VerificationCodeType type);
    
    /**
     * 获取验证码类型
     * 
     * @return 验证码类型枚举
     */
    VerificationCodeType getType();
} 