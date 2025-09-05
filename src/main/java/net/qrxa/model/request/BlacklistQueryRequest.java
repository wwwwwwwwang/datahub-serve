package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.BlacklistTypeEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 黑名单查询请求
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Data
@Schema(description = "黑名单查询请求")
public class BlacklistQueryRequest {

    @Schema(description = "黑名单类型（EMAIL/DOMAIN/IP）", required = true)
    @NotNull(message = "黑名单类型不能为空")
    private BlacklistTypeEnum type;

    @Schema(description = "黑名单值", required = true)
    @NotBlank(message = "黑名单值不能为空")
    private String value;
} 