package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.framework.common.validation.ProcessFeedbackStatus;
import net.qrxa.model.enums.FeedbackStatus;

import javax.validation.constraints.NotNull;

/**
 * 用户反馈状态更新请求
 * 用于更新反馈状态的参数封装
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "用户反馈状态更新请求")
public class UserFeedbackStatusUpdateRequest {

    /**
     * 反馈ID
     */
    @NotNull(message = "反馈ID不能为空")
    @Schema(description = "反馈ID", example = "1")
    private Long id;

    /**
     * 反馈状态
     */
    @NotNull(message = "反馈状态不能为空")
    @ProcessFeedbackStatus
    @Schema(description = "反馈状态，只能是RESOLVED或IGNORED", example = "RESOLVED")
    private FeedbackStatus status;

    /**
     * 处理回复
     */
    @Schema(description = "处理回复", example = "已收到您的反馈，正在处理中...")
    private String reply;
}
