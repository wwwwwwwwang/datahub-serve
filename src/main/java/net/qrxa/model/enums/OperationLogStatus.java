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
public enum OperationLogStatus {

    SUCCESS(0, "正常"),
    ERROR(1, "异常");

    @EnumValue
    private final int value;
    private final String desc;

}