package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.FeedbackStatus;
import net.qrxa.model.enums.FeedbackType;

/**
 * 用户反馈分页查询请求参数
 * 用于接收前端分页查询反馈的请求参数
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "用户反馈分页查询请求参数")
public class UserFeedbackPageRequest {

    /**
     * 反馈用户ID
     */
    @Schema(description = "反馈用户ID")
    private Long userId;

    /**
     * 反馈类型
     */
    @Schema(description = "反馈类型")
    private FeedbackType feedbackType;

    /**
     * 处理状态
     */
    @Schema(description = "处理状态")
    private FeedbackStatus status;

    /**
     * 反馈内容关键词
     */
    @Schema(description = "反馈内容关键词")
    private String contentKeyword;

    /**
     * 联系方式关键词
     */
    @Schema(description = "联系方式关键词")
    private String contactKeyword;
}
