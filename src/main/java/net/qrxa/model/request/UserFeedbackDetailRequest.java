package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 用户反馈详情查询请求参数
 * 用于接收前端查询反馈详情的请求参数
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "用户反馈详情查询请求参数")
public class UserFeedbackDetailRequest {

    /**
     * 反馈ID
     */
    @NotNull(message = "反馈ID不能为空")
    @Schema(description = "反馈ID")
    private Long id;
}
