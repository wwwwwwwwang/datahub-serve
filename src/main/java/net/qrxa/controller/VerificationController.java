package net.qrxa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.common.verification.annotation.VerifyCode;
import net.qrxa.framework.common.verification.service.impl.CaptchaVerificationService;
import net.qrxa.framework.common.verification.service.impl.EmailVerificationService;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.User;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;
import net.qrxa.service.UserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 验证码控制器
 * 提供验证码相关接口，包括图形验证码、邮箱验证码、短信验证码等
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
    private final CaptchaVerificationService captchaVerificationService;
    private final EmailVerificationService emailVerificationService;
    private final UserService userService;
    
    /**
     * 获取验证码
     * 生成图形验证码并返回给前端
     *
     * @return 验证码信息，包含验证码图片和验证码ID
     */
    @Operation(summary = "获取图形验证码")
    @GetMapping("/captcha")
    public Result<Map<String, Object>> getCaptcha() {
        // 使用图形验证码服务生成验证码
        VerificationCodeResponse captchaResult = captchaVerificationService.generateCaptcha();
        
        // 返回验证码信息
        Map<String, Object> data = new HashMap<>(4);
        data.put("key", captchaResult.getKey());
        data.put("image", captchaResult.getImage());
        data.put("expireTime", captchaResult.getExpireTime());
        data.put("type", captchaResult.getType());

        return success(data);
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
    @VerifyCode(type = VerificationCodeType.CAPTCHA, accountField = "key", codeField = "code")
    public Result<Void> sendCode(
            @Parameter(description = "发送验证码参数") @Validated @RequestBody VerificationCodeRequest request) {
        
        // 验证账号是否存在
        User user = userService.getByEmailOrPhone(request.getAccount());
        switch (request.getAction()) {
            case LOGIN:
            case RESET_PASSWORD:
            case CHANGE_EMAIL_OR_PHONE:
                ServiceAssert.state(user != null, 
                    ErrorCode.USER_NOT_FIND.code(), 
                    String.format("账号：%s 未找到关联账户", request.getAccount()));
                break;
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
        if (request.getType() == VerificationCodeType.EMAIL) {
            emailVerificationService.sendCode(codeRequest);
        } else {
            throw new UnsupportedOperationException("暂不支持该验证码类型: " + request.getType());
        }
        return success("验证码发送成功");
    }
    
}