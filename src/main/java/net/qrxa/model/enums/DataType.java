package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据类型枚举
 * 用于输入类型和输出类型
 *
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
@Schema(description = "数据类型")
public enum DataType {

    /**
     * 字符串
     */
    STRING(0, "字符串"),

    /**
     * 图片
     */
    IMAGE(1, "图片");

    /**
     * 类型值
     */
    @EnumValue
    @JsonValue
    @Schema(description = "类型值")
    private final Integer value;

    /**
     * 类型描述
     */
    @Schema(description = "类型描述")
    private final String desc;

    /**
     * 根据类型值获取枚举
     *
     * @param value 类型值
     * @return 枚举值
     */
    public static DataType getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (DataType type : values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }
}
