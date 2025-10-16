package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 前端组件类型枚举
 * 用于定义数据字段的前端展示组件
 *
 * @author qrxa
 */
@Getter
@AllArgsConstructor
@Schema(description = "前端组件类型")
public enum ComponentType {

    /**
     * 文本框
     */
    INPUT(0, "文本框"),

    /**
     * 下拉选择框
     */
    SELECT(1, "下拉选择框"),

    /**
     * 日期时间
     */
    DATETIME(2, "日期时间");

    /**
     * 类型值
     */
    @EnumValue
    @Schema(description = "类型值")
    private final int value;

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
    public static ComponentType getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (ComponentType type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        return null;
    }
}

