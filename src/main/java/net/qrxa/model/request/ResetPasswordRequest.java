package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Data
@Schema(description = "重置密码请求")
public class ResetPasswordRequest {
    
    @Schema(description = "邮箱")
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @Schema(description = "验证码")
    @NotBlank(message = "验证码不能为空")
    private String code;
    
    @Schema(description = "新密码")
    @NotBlank(message = "新密码不能为空")
    // 密码格式验证: 必须包含大小写字母和数字，长度在8-16之间
    // @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,16}$",
    //         message = "密码必须包含大小写字母和数字，长度在8-16之间")
    private String newPassword;
} 