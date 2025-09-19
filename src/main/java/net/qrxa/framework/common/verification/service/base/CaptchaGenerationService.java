package net.qrxa.framework.common.verification.service.base;

import net.qrxa.model.response.VerificationCodeResponse;

/**
 * 图形验证码生成服务接口
 * 专门负责生成可视化验证码（图形验证码、滑块验证码等）
 *
 * @author qrxa
 * @date 2024/09/19
 */
public interface CaptchaGenerationService {

    /**
     * 生成图形验证码
     *
     * @return 验证码响应，包含图片和相关信息
     */
    VerificationCodeResponse generateCaptcha();
}
