package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.SendResetCodeAction;
import net.qrxa.model.enums.VerificationCodeType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 验证码请求
 */
@Data
public class VerificationCodeRequest {

    @NotBlank(message = "接收验证码的账号不能为空")
    @Pattern(regexp = "^(?:[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}|1[3-9]\\d{9})$",
            message = "请输入正确的邮箱或手机号")
    @Schema(description = "邮箱或手机号", required = true)
    private String account;

    @Schema(description = "验证码类型：EMAIL-邮箱验证码，SMS-短信验证码", required = true)
    @NotNull(message = "验证码类型不能为空")
    private VerificationCodeType type;

    @Schema(description = "验证类型：LOGIN-登录，REGISTER-注册，RESET_PASSWORD-重置密码，VERIFY-验证", required = true)
    @NotNull(message = "验证类型不能为空")
    private SendResetCodeAction action;

    @NotBlank(message = "图形验证码不能为空")
    @Schema(description = "图形验证码内容")
    private String code;

    @NotBlank(message = "图形验证码标识不能为空")
    @Schema(description = "图形验证码标识key")
    private String key;
} 