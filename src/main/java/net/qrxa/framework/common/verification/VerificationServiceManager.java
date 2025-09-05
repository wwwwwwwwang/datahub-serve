package net.qrxa.framework.common.verification;

import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;

/**
 * 验证码服务管理器接口
 * 定义验证码服务的统一访问点，协调不同类型的验证码服务
 * 
 * @author qrxa
 * @date 2024/04/02
 */
public interface VerificationServiceManager {
    /**
     * 生成图形验证码
     * 
     * @return 验证码响应，包含图片、uuid等信息
     */
    VerificationCodeResponse generateCaptcha();
    
    /**
     * 发送验证码
     * 根据请求类型调用相应的验证码服务
     * 
     * @param request 验证码请求参数
     */
    void sendCode(VerificationCodeRequest request);
    
    /**
     * 验证验证码
     * 根据类型调用相应的验证码服务进行验证
     * 
     * @param account 账号（邮箱、手机号或验证码ID）
     * @param code 验证码内容
     * @param type 验证码类型
     * @return 验证结果，true表示验证成功，false表示验证失败
     */
    boolean verifyCode(String account, String code, VerificationCodeType type);
    
    /**
     * 删除验证码
     * 根据类型调用相应的验证码服务删除验证码
     * 
     * @param account 账号（邮箱、手机号或验证码ID）
     * @param type 验证码类型
     */
    void removeCode(String account, VerificationCodeType type);
    
    /**
     * 获取指定类型的验证码服务
     * 
     * @param type 验证码类型
     * @return 验证码服务实现
     */
    CodeVerificationService getService(VerificationCodeType type);
} 