package net.qrxa.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * 统一验证码响应
 * 支持图形验证码
 *
 * @author qrxa
 * @date 2024/09/19
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // 只序列化非null字段
public class UniversalCaptchaResponse {

    /**
     * 验证码标识
     */
    private String key;

    /**
     * 图片（Base64）
     * 图形验证码图片
     */
    private String image;

    /**
     * 过期时间（毫秒时间戳）
     */
    private Long expireTime;

    /**
     * 验证码类型
     */
    private String type;


    /**
     * 创建图形验证码响应
     *
     * @param key        验证码标识
     * @param image      验证码图片
     * @param expireTime 过期时间
     * @return 统一验证码响应
     */
    public static UniversalCaptchaResponse forImageCaptcha(String key, String image, Long expireTime) {
        return UniversalCaptchaResponse.builder()
                .key(key)
                .image(image)
                .expireTime(expireTime)
                .type("CAPTCHA")
                .build();
    }

}
