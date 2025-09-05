package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 认证响应结果
 * 包含JWT令牌等认证信息
 *
 * @date 2024/01/01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "认证响应结果")
public class AuthResponse {
    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 令牌类型
     * 固定为Bearer
     */
    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType;

    /**
     * 访问令牌
     * 用于访问受保护的资源
     */
    @Schema(description = "访问令牌")
    private String accessToken;

    /**
     * 刷新令牌
     * 用于获取新的访问令牌
     */
    @Schema(description = "刷新令牌")
    private String refreshToken;

    /**
     * 访问令牌过期时间（秒）
     * 前端可根据此值实现无感刷新
     */
    @Schema(description = "访问令牌过期时间（秒）")
    private Long accessExpiresIn;

    /**
     * 刷新令牌过期时间（秒）
     * 前端可根据此值判断何时需要重新登录
     */
    @Schema(description = "刷新令牌过期时间（秒）")
    private Long refreshExpiresIn;
}