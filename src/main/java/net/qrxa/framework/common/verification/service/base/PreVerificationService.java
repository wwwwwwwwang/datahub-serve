package net.qrxa.framework.common.verification.service.base;

import java.util.Map;

/**
 * 预验证服务接口
 * 用于需要预验证功能的验证码服务（如滑块验证码）
 *
 * @author qrxa
 * @date 2024/09/19
 */
public interface PreVerificationService {

    /**
     * 预验证验证码
     * 只验证不消费，用于提供即时反馈
     *
     * @param account 账号标识
     * @param code    验证码内容
     * @return 验证结果详情
     */
    Map<String, Object> preVerifyCode(String account, String code);
}
