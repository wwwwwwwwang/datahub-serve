package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 刷新Token请求
 * 
 * @date 2023/04/18
 */
@Data
@Schema(description = "刷新Token请求")
public class RefreshTokenRequest {
    
    /**
     * 刷新令牌
     */
    @NotBlank(message = "刷新令牌不能为空")
    @Schema(description = "刷新令牌", required = true)
    private String refreshToken;
} 