package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Min;

/**
 * 邮件限制配置DTO
 * 用于更新邮件发送限制和自动封禁配置
 *
 * @author qrxa
 * @date 2024/04/12
 */
@Data
@Schema(description = "邮件限制配置参数")
public class EmailLimitDto {

    @Schema(description = "单个邮箱每日最大发送次数")
    @Min(value = 1, message = "每日发送次数必须大于0")
    private Integer maxPerDay;

    @Schema(description = "单个邮箱每小时最大发送次数")
    @Min(value = 1, message = "每小时发送次数必须大于0")
    private Integer maxPerHour;

    @Schema(description = "两次发送之间的最小间隔（秒）")
    @Min(value = 1, message = "发送间隔必须大于0")
    private Integer minInterval;

    @Schema(description = "是否启用自动封禁功能")
    private Boolean enableAutoBlock;

    @Schema(description = "自动封禁失败阈值（24小时内失败次数超过此值将被自动封禁）")
    @Min(value = 1, message = "失败阈值必须大于0")
    private Integer failureThreshold;

    /**
     * 验证自动封禁配置的合法性
     * 当enableAutoBlock为true时，failureThreshold必须有值
     *
     * @return 如果配置有效返回true，否则返回false
     */
    @AssertTrue(message = "启用自动封禁时，失败阈值不能为空")
    public boolean isValidAutoBlockConfig() {
        return !Boolean.TRUE.equals(enableAutoBlock) || failureThreshold != null;
    }
}
