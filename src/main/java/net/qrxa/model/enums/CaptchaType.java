package net.qrxa.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 图形验证码类型枚举
 * 
 * @author qrxa
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
public enum CaptchaType {
    
    MATH("math", "数学运算"),
    CHAR("char", "字符"),
    CHINESE("chinese", "中文"),
    ARITHMETIC("arithmetic", "算数");
    
    private final String code;
    private final String desc;
} 