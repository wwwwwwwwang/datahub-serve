package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 性别枚举
 * 
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
public enum Gender {
    
    UNKNOWN(0, "保密"),
    MALE(1, "男"),
    FEMALE(2, "女");

    @EnumValue
    private final int value;
    
    private final String desc;
}