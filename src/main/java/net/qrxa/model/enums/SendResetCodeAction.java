package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SendResetCodeAction {
    LOGIN(0, "登录"),
    REGISTER(1, "注册"),
    RESET_PASSWORD(2, "重置密码"),
    VERIFY(3, "验证"),
    // 更换邮箱/手机号
    CHANGE_EMAIL_OR_PHONE(4, "更换邮箱/手机号");

    @EnumValue
    private final int value;
    private final String desc;
}