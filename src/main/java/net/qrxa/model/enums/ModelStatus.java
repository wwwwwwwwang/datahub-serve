package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 模型状态枚举
 *
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
@Schema(description = "模型状态")
public enum ModelStatus {

    /**
     * 上线
     */
    ONLINE(1, "上线"),

    /**
     * 下线
     */
    OFFLINE(0, "下线");

    /**
     * 状态码
     */
    @EnumValue
    @JsonValue
    @Schema(description = "状态码")
    private final Integer code;

    /**
     * 状态描述
     */
    @Schema(description = "状态描述")
    private final String desc;

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举值
     */
    public static ModelStatus getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ModelStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
