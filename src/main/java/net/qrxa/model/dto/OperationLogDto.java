package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.BusinessType;
import net.qrxa.model.enums.OperationLogStatus;
import net.qrxa.model.enums.OperatorType;

import java.util.Date;

/**
 * 操作日志查询条件DTO
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Data
@Schema(description = "操作日志查询条件")
public class OperationLogDto {

    @Schema(description = "操作模块")
    private String title;

    @Schema(description = "业务类型")
    private BusinessType businessType;

    @Schema(description = "请求方式")
    private String requestMethod;

    @Schema(description = "请求URL")
    private String requestUrl;

    @Schema(description = "操作状态（0正常 1异常）")
    private OperationLogStatus status;

    @Schema(description = "操作类型")
    private OperatorType operatorType;

    @Schema(description = "操作人员")
    private String operName;

    @Schema(description = "操作IP")
    private String operIp;

    @Schema(description = "开始时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;
}
