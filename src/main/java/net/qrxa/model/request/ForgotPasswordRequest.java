package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 忘记密码请求DTO
 */
@Data
@Schema(description = "忘记密码请求参数")
public class ForgotPasswordRequest {

    @NotBlank(message = "接收验证码的账号不能为空")
    @Pattern(regexp = "^(?:[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}|1[3-9]\\d{9})$", 
            message = "请输入正确的邮箱或手机号")
    @Schema(description = "邮箱或手机号", required = true)
    private String account;

    @NotBlank(message = "新密码不能为空")
    @Schema(description = "新密码", required = true)
    private String newPassword;

    @NotBlank(message = "验证码不能为空")
    @Schema(description = "验证码", required = true)
    private String code;

    @Schema(description = "验证码类型：email-邮箱验证码，sms-短信验证码", required = true)
    @Pattern(regexp = "^(email|sms)$", message = "验证码类型只能是email或sms")
    private String type;
} 