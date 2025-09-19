package net.qrxa.framework.common.verification.service.base;

import net.qrxa.model.enums.VerificationCodeType;

/**
 * 验证码服务基础接口
 * 定义所有验证码服务的核心功能
 *
 * @author qrxa
 * @date 2024/09/19
 */
public interface VerificationService {

    /**
     * 验证验证码
     *
     * @param account 账号（邮箱/手机号/验证码ID等）
     * @param code    验证码内容
     * @param type    验证码类型
     * @return 是否验证通过
     */
    boolean verifyCode(String account, String code, VerificationCodeType type);

    /**
     * 删除验证码
     *
     * @param account 账号
     * @param type    验证码类型
     */
    void removeCode(String account, VerificationCodeType type);

    /**
     * 获取验证码类型
     *
     * @return 验证码类型枚举
     */
    VerificationCodeType getType();
}
