package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.BlacklistTypeEnum;

import java.util.Date;

/**
 * 邮件黑名单查询条件DTO
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Data
@Schema(description = "邮件黑名单查询参数")
public class EmailBlacklistDto {

    @Schema(description = "黑名单类型（EMAIL：邮箱地址/DOMAIN：域名/IP：IP地址）")
    private BlacklistTypeEnum type;

    @Schema(description = "黑名单内容值（根据类型可能是邮箱地址、域名或IP地址）")
    private String value;

    @Schema(description = "加入黑名单的具体原因说明")
    private String reason;

    @Schema(description = "查询条件：封禁时间范围的起始时间")
    private Date startBlockTime;

    @Schema(description = "查询条件：封禁时间范围的结束时间")
    private Date endBlockTime;

    @Schema(description = "查询条件：黑名单过期时间范围的起始时间")
    private Date startExpireTime;

    @Schema(description = "查询条件：黑名单过期时间范围的结束时间")
    private Date endExpireTime;

}
