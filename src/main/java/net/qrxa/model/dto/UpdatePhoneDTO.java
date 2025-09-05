package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "更换手机请求参数")
public class UpdatePhoneDTO {

    @Schema(description = "旧手机地址")
    @NotBlank(message = "旧手机不能为空")
    @Pattern(regexp = "^[1][3,4,5,6,7,8,9][0-9]{9}$", message = "手机格式不正确")
    private String oldPhone;

    @Schema(description = "新手机地址")
    @NotBlank(message = "新手机不能为空")
    @Pattern(regexp = "^[1][3,4,5,6,7,8,9][0-9]{9}$", message = "手机格式不正确")
    private String newPhone;

    @Schema(description = "验证码")
    @NotBlank(message = "验证码不能为空")
    private String code;

    @Schema(hidden = true)
    private Long userId;
} 