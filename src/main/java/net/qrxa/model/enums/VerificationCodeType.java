package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 验证码类型枚举
 * 定义系统支持的各种验证码类型
 * 
 * @author qrxa
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
public enum VerificationCodeType {
    EMAIL(0, "邮箱"),
    CAPTCHA(2, "图形验证码"),
    SLIDER(3, "滑块验证码");

    @EnumValue
    private final int value;
    private final String desc;
}