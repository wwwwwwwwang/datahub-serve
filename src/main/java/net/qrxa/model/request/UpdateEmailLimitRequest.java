package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Min;

@Data
@Schema(description = "更新邮件发送限制请求")
public class UpdateEmailLimitRequest {
    
    @Schema(description = "单个邮箱每日最大发送次数")
    @Min(value = 1, message = "每日发送次数必须大于0")
    private Integer maxPerDay;
    
    @Schema(description = "单个邮箱每小时最大发送次数")
    @Min(value = 1, message = "每小时发送次数必须大于0")
    private Integer maxPerHour;
    
    @Schema(description = "两次发送之间的最小间隔（秒）")
    @Min(value = 1, message = "发送间隔必须大于0")
    private Integer minInterval;
} 