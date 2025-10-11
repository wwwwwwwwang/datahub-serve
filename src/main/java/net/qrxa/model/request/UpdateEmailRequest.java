package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Data
@Schema(description = "更换邮箱请求参数")
public class UpdateEmailRequest {

    @Schema(description = "旧邮箱地址")
    @NotBlank(message = "旧邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String oldEmail;

    @Schema(description = "新邮箱地址")
    @NotBlank(message = "新邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String newEmail;

    @Schema(description = "验证码")
    @NotBlank(message = "验证码不能为空")
    private String code;

    @Schema(hidden = true)
    private Long userId;
} 