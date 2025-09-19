package net.qrxa.model.response;

import lombok.Builder;
import lombok.Data;

/**
 * 滑块验证码响应
 *
 * @author qrxa
 * @date 2024/09/19
 */
@Data
@Builder
public class SliderVerificationCodeResponse {

    /**
     * 验证码标识
     */
    private String key;

    /**
     * 背景图片（Base64）
     */
    private String backgroundImage;

    /**
     * 滑块图片（Base64）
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
     */
    private Integer y;
}
