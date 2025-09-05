package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 邮件时间范围查询请求
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Data
@Schema(description = "邮件时间范围查询请求")
public class EmailTimeRangeRequest {

    @Schema(description = "邮箱地址", required = true)
    @NotBlank(message = "邮箱地址不能为空")
    private String email;

    @Schema(description = "开始时间", required = true)
    @NotNull(message = "开始时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @Schema(description = "结束时间", required = true)
    @NotNull(message = "结束时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
} 