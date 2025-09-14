package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;
import net.qrxa.model.enums.FeedbackStatus;
import net.qrxa.model.enums.FeedbackType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 用户反馈实体类
 * 用于存储用户反馈信息
 *
 * @date 2024/01/01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_user_feedback")
@Schema(description = "用户反馈信息")
public class UserFeedback extends BaseEntity {

    /**
     * 反馈用户ID
     */
    @NotNull(message = "反馈用户ID不能为空")
    @Schema(description = "反馈用户ID")
    private Long userId;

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
     * 处理状态
     * 状态流转：待处理(PENDING) -> 已解决(RESOLVED)/已忽略(IGNORED)
     * 默认状态为待处理，管理员处理后可设置为已解决或已忽略
     */
    @Schema(description = "处理状态：待处理(PENDING) -> 已解决(RESOLVED)/已忽略(IGNORED)")
    private FeedbackStatus status;

    /**
     * 处理结果/回复
     */
    @Schema(description = "处理结果/回复")
    private String reply;

    /**
     * 图片附件路径
     * 存储多个图片路径，使用逗号分隔，最多支持9张图片
     * 支持用户上传截图等图片文件来辅助说明问题
     */
    @Schema(description = "图片附件路径，多个路径用逗号分隔，最多9张")
    private String imagePaths;
}
