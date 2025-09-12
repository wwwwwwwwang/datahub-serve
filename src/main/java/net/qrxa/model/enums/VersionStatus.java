package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 版本状态枚举
 *
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
@Schema(description = "版本状态")
public enum VersionStatus {

    /**
     * 下线/隐藏
     */
    OFFLINE(0, "下线/隐藏"),

    /**
     * 上线
     */
    ONLINE(1, "上线");

    /**
     * 状态值
     */
    @EnumValue
    @JsonValue
    @Schema(description = "状态值")
    private final Integer value;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private final String desc;

    /**
     * 根据状态值获取枚举
     *
     * @param value 状态值
     * @return 枚举值
     */
    public static VersionStatus getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (VersionStatus status : values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        return null;
    }
}
