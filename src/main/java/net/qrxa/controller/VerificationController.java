package net.qrxa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.common.verification.annotation.VerifyCode;
import net.qrxa.framework.common.verification.service.VerificationServiceManager;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.User;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.SliderVerificationRequest;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.SliderVerificationCodeResponse;
import net.qrxa.model.response.UniversalCaptchaResponse;
import net.qrxa.model.response.VerificationCodeResponse;
import net.qrxa.service.UserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 验证码控制器
 * 提供验证码相关接口，包括图形验证码、邮箱验证码、滑块验证码等
 * 
 * @author qrxa
 * @date 2024/04/02
 */
@Tag(name = "验证码管理", description = "提供验证码相关接口")
@Slf4j
@RestController
@RequestMapping("/verification")
@RequiredArgsConstructor
public class VerificationController extends BaseController {
    private final VerificationServiceManager verificationServiceManager;
    private final UserService userService;
    
    /**
     * 获取图形验证码
     * 根据类型生成对应的图形验证码并返回给前端
     *
     * @param type 验证码类型：CAPTCHA-图形验证码，SLIDER-滑块验证码
     * @return 统一验证码响应，包含验证码图片和相关信息
     */
    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha/{type}")
    public Result<UniversalCaptchaResponse> getCaptcha(
            @Parameter(description = "验证码类型：CAPTCHA-图形验证码，SLIDER-滑块验证码", required = true)
            @PathVariable VerificationCodeType type) {

        switch (type) {
            case CAPTCHA:
                // 生成图形验证码
                VerificationCodeResponse captchaResult = verificationServiceManager
                        .generateCaptcha(VerificationCodeType.CAPTCHA);

                return success(UniversalCaptchaResponse.forImageCaptcha(
                        captchaResult.getKey(),
                        captchaResult.getImage(),
                        captchaResult.getExpireTime()
                ));

            case SLIDER:
                log.info("接收滑块验证码生成请求");
                // 生成滑块验证码
                SliderVerificationCodeResponse sliderResult = verificationServiceManager.generateSliderCaptcha();
                log.info("滑块验证码生成完成，返回给前端: key={}, y={}",
                        sliderResult.getKey(), sliderResult.getY());

                return success(UniversalCaptchaResponse.forSliderCaptcha(
                        sliderResult.getKey(),
                        sliderResult.getBackgroundImage(),
                        sliderResult.getSliderImage(),
                        sliderResult.getY(),
                        sliderResult.getExpireTime()
                ));

            default:
                throw new ServiceException("不支持的验证码类型: " + type.getDesc());
        }
    }

    
    /**
     * 发送验证码
     * 根据不同情况验证账号并发送验证码
     *
     * @param request 发送验证码请求参数
     * @return 发送结果
     */
    @Operation(summary = "发送验证码")
    @PostMapping("/sendCode")
    @VerifyCode(type = VerificationCodeType.EMAIL, accountField = "key", codeField = "code")
    public Result<Void> sendCode(
            @Parameter(description = "发送验证码参数") @Validated @RequestBody VerificationCodeRequest request) {
        
        // 验证账号是否存在
        User user = userService.getByEmailOrPhone(request.getAccount());
        switch (request.getAction()) {
            case LOGIN:
            case RESET_PASSWORD:
                ServiceAssert.state(user != null,
                    ErrorCode.USER_NOT_FIND.code(), 
                    String.format("账号：%s 未找到关联账户", request.getAccount()));
                break;
            case CHANGE_EMAIL_OR_PHONE:
            case REGISTER:
                ServiceAssert.state(user == null, 
                    ErrorCode.DUPLICATE_ERROR.code(), 
                    String.format("账号：%s 已存在", request.getAccount()));
                break;
            default:
                break;
        }
        
        // 使用验证码服务发送验证码
        VerificationCodeRequest codeRequest = new VerificationCodeRequest();
        codeRequest.setAccount(request.getAccount());
        codeRequest.setType(request.getType());
        codeRequest.setAction(request.getAction());
        // 根据类型发送验证码
        verificationServiceManager.sendCode(request.getType(), codeRequest);
        return success("验证码发送成功");
    }

    /**
     * 验证滑块验证码
     * 验证用户拖动滑块的位置是否正确
     * <p>
     * 使用场景：
     * 1. 前端预验证：用户完成拖动后立即验证，提供即时反馈
     * 2. 独立验证：只需要验证码校验，不涉及业务逻辑的场景
     * 3. 开发调试：独立测试滑块验证码功能
     * <p>
     * 注意：此接口验证成功后不会自动删除验证码，验证码仍可用于后续的业务接口
     *
     * @param request 滑块验证请求参数
     * @return 验证结果
     */
    @Operation(summary = "验证滑块验证码（预验证，不消费验证码）")
    @PostMapping("/slider/verify")
    public Result<Map<String, Object>> verifySlider(
            @Parameter(description = "滑块验证参数") @Validated @RequestBody SliderVerificationRequest request) {

        log.info("接收滑块验证码验证请求: key={}, code={}", request.getKey(), request.getCode());
        
        // 使用滑块验证码服务进行预验证
        Map<String, Object> result = verificationServiceManager
                .preVerifyCode(VerificationCodeType.SLIDER, request.getKey(), request.getCode().toString());

        boolean success = (Boolean) result.get("success");
        log.info("滑块验证码验证完成: key={}, code={}, result={}",
                request.getKey(), request.getCode(), success ? "成功" : "失败");

        return success(result);
    }
    
}