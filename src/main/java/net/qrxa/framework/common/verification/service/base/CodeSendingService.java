package net.qrxa.framework.common.verification.service.base;

import net.qrxa.model.request.VerificationCodeRequest;

/**
 * 验证码发送服务接口
 * 专门负责发送验证码（邮箱验证码等）
 *
 * @author qrxa
 * @date 2024/09/19
 */
public interface CodeSendingService {

    /**
     * 发送验证码
     *
     * @param request 发送验证码请求参数
     */
    void sendCode(VerificationCodeRequest request);
}
