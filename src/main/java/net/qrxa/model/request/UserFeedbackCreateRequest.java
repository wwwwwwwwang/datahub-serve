package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.framework.common.validation.MaxImageCount;
import net.qrxa.model.enums.FeedbackType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 用户反馈创建请求参数
 * 用于接收前端创建反馈的请求参数
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "用户反馈创建请求参数")
public class UserFeedbackCreateRequest {

    /**
     * 反馈类型
     */
    @NotNull(message = "反馈类型不能为空")
    @Schema(description = "反馈类型")
    private FeedbackType feedbackType;

    /**
     * 反馈内容
     */
    @NotBlank(message = "反馈内容不能为空")
    @Schema(description = "反馈内容")
    private String content;

    /**
     * 联系方式(邮箱/电话/微信等)
     */
    @Schema(description = "联系方式")
    private String contact;

    /**
     * 图片附件路径
     * 多个图片路径使用逗号分隔，最多支持9张图片
     * 支持上传截图等图片文件来辅助说明问题
     */
    @MaxImageCount(9)
    @Schema(description = "图片附件路径，多个路径用逗号分隔，最多9张", example = "/uploads/feedback/screenshot1.png,/uploads/feedback/screenshot2.png")
    private String imagePaths;
}
