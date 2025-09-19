package net.qrxa.framework.common.verification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.verification.service.base.CaptchaGenerationService;
import net.qrxa.framework.common.verification.service.base.CodeSendingService;
import net.qrxa.framework.common.verification.service.base.PreVerificationService;
import net.qrxa.framework.common.verification.service.base.VerificationService;
import net.qrxa.framework.common.verification.service.impl.SliderVerificationService;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 验证码服务管理器
 * 统一管理和调度各种验证码服务
 *
 * @author qrxa
 * @date 2024/09/19
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationServiceManager {

    private final List<VerificationService> verificationServices;

    /**
     * 根据类型获取验证服务
     */
    public Optional<VerificationService> getVerificationService(VerificationCodeType type) {
        return verificationServices.stream()
                .filter(service -> service.getType() == type)
                .findFirst();
    }

    /**
     * 根据类型获取图形验证码生成服务
     */
    public Optional<CaptchaGenerationService> getCaptchaGenerationService(VerificationCodeType type) {
        return verificationServices.stream()
                .filter(service -> service.getType() == type)
                .filter(service -> service instanceof CaptchaGenerationService)
                .map(service -> (CaptchaGenerationService) service)
                .findFirst();
    }

    /**
     * 根据类型获取验证码发送服务
     */
    public Optional<CodeSendingService> getCodeSendingService(VerificationCodeType type) {
        return verificationServices.stream()
                .filter(service -> service.getType() == type)
                .filter(service -> service instanceof CodeSendingService)
                .map(service -> (CodeSendingService) service)
                .findFirst();
    }

    /**
     * 根据类型获取预验证服务
     */
    public Optional<PreVerificationService> getPreVerificationService(VerificationCodeType type) {
        return verificationServices.stream()
                .filter(service -> service.getType() == type)
                .filter(service -> service instanceof PreVerificationService)
                .map(service -> (PreVerificationService) service)
                .findFirst();
    }

    /**
     * 生成验证码
     *
     * @param type 验证码类型
     * @return 验证码响应
     * @throws ServiceException 当不支持该验证码类型时
     */
    public VerificationCodeResponse generateCaptcha(VerificationCodeType type) {
        return getCaptchaGenerationService(type)
                .map(CaptchaGenerationService::generateCaptcha)
                .orElseThrow(() -> new ServiceException("不支持的验证码类型: " + type.getDesc()));
    }

    /**
     * 生成滑块验证码
     *
     * @return 滑块验证码响应
     * @throws ServiceException 当滑块验证码服务不可用时
     */
    public net.qrxa.model.response.SliderVerificationCodeResponse generateSliderCaptcha() {
        return ((SliderVerificationService)
                getCaptchaGenerationService(VerificationCodeType.SLIDER)
                        .orElseThrow(() -> new ServiceException("滑块验证码服务不可用")))
                .generateSliderCaptcha();
    }

    /**
     * 发送验证码
     *
     * @param type    验证码类型
     * @param request 发送请求
     * @throws ServiceException 当不支持该验证码类型时
     */
    public void sendCode(VerificationCodeType type, VerificationCodeRequest request) {
        CodeSendingService service = getCodeSendingService(type)
                .orElseThrow(() -> new ServiceException("不支持的验证码类型: " + type.getDesc()));
        service.sendCode(request);
    }

    /**
     * 验证验证码
     */
    public boolean verifyCode(VerificationCodeType type, String account, String code) {
        return getVerificationService(type)
                .map(service -> service.verifyCode(account, code, type))
                .orElse(false);
    }

    /**
     * 预验证验证码
     *
     * @param type    验证码类型
     * @param account 账号标识
     * @param code    验证码内容
     * @return 验证结果详情
     * @throws ServiceException 当不支持该验证码类型时
     */
    public Map<String, Object> preVerifyCode(VerificationCodeType type, String account, String code) {
        return getPreVerificationService(type)
                .map(service -> service.preVerifyCode(account, code))
                .orElseThrow(() -> new ServiceException("不支持预验证的验证码类型: " + type.getDesc()));
    }

    /**
     * 删除验证码
     */
    public void removeCode(VerificationCodeType type, String account) {
        getVerificationService(type)
                .ifPresent(service -> service.removeCode(account, type));
    }
}
