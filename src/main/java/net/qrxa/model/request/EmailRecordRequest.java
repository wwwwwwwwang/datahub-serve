package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 邮件发送记录请求
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Data
@Schema(description = "邮件发送记录请求")
public class EmailRecordRequest {

    @Schema(description = "收件人邮箱", required = true)
    @NotBlank(message = "收件人邮箱不能为空")
    private String email;

    @Schema(description = "邮件主题", required = true)
    @NotBlank(message = "邮件主题不能为空")
    private String subject;

    @Schema(description = "邮件内容", required = true)
    @NotBlank(message = "邮件内容不能为空")
    private String content;

    @Schema(description = "发送是否成功", required = true)
    private boolean success;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "发送者IP", required = true)
    @NotBlank(message = "发送者IP不能为空")
    private String ip;
} 