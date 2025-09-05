package net.qrxa.model.response;

import lombok.Builder;
import lombok.Data;

/**
 * 验证码响应
 */
@Data
@Builder
public class VerificationCodeResponse {
    
    /**
     * 验证码标识
     */
    private String key;
    
    /**
     * 验证码图片（Base64）
     */
    private String image;
    
    /**
     * 过期时间
     */
    private Long expireTime;
    
    /**
     * 验证码类型
     */
    private String type;
} 