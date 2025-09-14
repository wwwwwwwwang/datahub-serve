package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 反馈类型枚举
 * 定义用户反馈的类型分类
 *
 * @date 2024/01/01
 */
@Getter
@AllArgsConstructor
public enum FeedbackType {

    /**
     * 其他
     */
    OTHER(0, "其他"),

    /**
     * 功能建议
     */
    FEATURE_SUGGESTION(1, "功能建议"),

    /**
     * 界面体验
     */
    UI_EXPERIENCE(2, "界面体验"),

    /**
     * 性能问题
     */
    PERFORMANCE_ISSUE(3, "性能问题"),

    /**
     * BUG反馈
     */
    BUG_REPORT(4, "BUG反馈");

    @EnumValue
    private final int value;
    private final String desc;
}
