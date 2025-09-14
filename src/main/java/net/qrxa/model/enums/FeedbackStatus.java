package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 反馈状态枚举
 * 定义用户反馈的处理状态
 *
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
public enum FeedbackStatus {

    /**
     * 待处理
     */
    PENDING(0, "待处理"),

    /**
     * 已解决
     */
    RESOLVED(1, "已解决"),

    /**
     * 已忽略
     */
    IGNORED(2, "已忽略");

    @EnumValue
    private final int value;
    private final String desc;
}
