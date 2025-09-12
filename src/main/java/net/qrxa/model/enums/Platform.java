package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 平台类型枚举
 *
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
@Schema(description = "平台类型")
public enum Platform {

    /**
     * Android
     */
    ANDROID(0, "Android"),

    /**
     * iOS
     */
    IOS(1, "iOS");

    /**
     * 平台值
     */
    @EnumValue
    @JsonValue
    @Schema(description = "平台值")
    private final Integer value;

    /**
     * 平台描述
     */
    @Schema(description = "平台描述")
    private final String desc;

    /**
     * 根据平台值获取枚举
     *
     * @param value 平台值
     * @return 枚举值
     */
    public static Platform getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (Platform platform : values()) {
            if (platform.getValue().equals(value)) {
                return platform;
            }
        }
        return null;
    }
}
