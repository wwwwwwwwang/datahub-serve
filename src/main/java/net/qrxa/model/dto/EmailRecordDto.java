package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Past;
import java.util.Date;

/**
 * 邮件记录查询条件DTO
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Data
@Schema(description = "邮件记录查询条件")
public class EmailRecordDto {

    @Schema(description = "收件人邮箱")
    @Email(message = "邮箱格式不正确")
    private String email;

    @Schema(description = "邮件主题")
    private String subject;

    @Schema(description = "发送状态(true:成功,false:失败)")
    private Boolean status;

    @Schema(description = "开始时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;
}
