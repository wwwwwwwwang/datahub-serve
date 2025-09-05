package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.BlacklistTypeEnum;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 添加黑名单请求
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Data
@Schema(description = "添加黑名单请求")
public class AddBlacklistRequest {

    @Schema(description = "黑名单类型（EMAIL/DOMAIN/IP）", required = true)
    @NotNull(message = "黑名单类型不能为空")
    private BlacklistTypeEnum type;

    @Schema(description = "黑名单值", required = true)
    @NotBlank(message = "黑名单值不能为空")
    private String value;

    @Schema(description = "拉黑原因")
    private String reason;

    @Schema(description = "过期时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;
} 