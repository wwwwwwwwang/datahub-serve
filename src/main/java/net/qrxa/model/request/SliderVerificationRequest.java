package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 滑块验证码验证请求
 *
 * @author qrxa
 * @date 2024/09/19
 */
@Data
public class SliderVerificationRequest {

    @NotBlank(message = "验证码标识不能为空")
    @Schema(description = "验证码标识key", required = true)
    private String key;

    @NotNull(message = "验证码不能为空")
    @Schema(description = "滑块X坐标作为验证码", required = true)
    private Integer code;
}
