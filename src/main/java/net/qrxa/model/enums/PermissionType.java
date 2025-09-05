package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 权限类型枚举
 * 
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
public enum PermissionType {
    
    DIRECTORY(0, "目录"),
    MENU(1, "菜单"),
    BUTTON(2, "按钮");

    @EnumValue
    private final int value;
    private final String desc;
}