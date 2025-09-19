package net.qrxa.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * 统一验证码响应
 * 支持图形验证码和滑块验证码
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
     * 主图片（Base64）
     * - 图形验证码：验证码图片
     * - 滑块验证码：背景图片
     */
    private String image;

    /**
     * 滑块图片（Base64）
     * 仅滑块验证码使用
     */
    private String sliderImage;

    /**
     * 过期时间（毫秒时间戳）
     */
    private Long expireTime;

    /**
     * 验证码类型
     */
    private String type;

    /**
     * Y轴位置（滑块在背景图上的Y坐标）
     * 仅滑块验证码使用
     */
    private Integer y;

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

    /**
     * 创建滑块验证码响应
     *
     * @param key             验证码标识
     * @param backgroundImage 背景图片
     * @param sliderImage     滑块图片
     * @param y               Y坐标
     * @param expireTime      过期时间
     * @return 统一验证码响应
     */
    public static UniversalCaptchaResponse forSliderCaptcha(String key, String backgroundImage, String sliderImage, Integer y, Long expireTime) {
        return UniversalCaptchaResponse.builder()
                .key(key)
                .image(backgroundImage)  // image字段存储背景图片
                .sliderImage(sliderImage)
                .y(y)
                .expireTime(expireTime)
                .type("SLIDER")
                .build();
    }
}
