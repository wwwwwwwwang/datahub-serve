package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 状态枚举
 * 
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
public enum Status {

    LOCKED(-1, "锁定"),
    DISABLED(0, "禁用"),
    ENABLED(1, "启用");

    @EnumValue
    private final int value;
    private final String desc;
}