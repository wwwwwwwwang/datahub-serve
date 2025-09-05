package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum OperatorType {
    OTHER(0, "其它"),
    MANAGE(1, "后台用户"),
    MOBILE(2, "手机端用户");

    @EnumValue
    private final int value;
    private final String desc;

    OperatorType(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }
} 