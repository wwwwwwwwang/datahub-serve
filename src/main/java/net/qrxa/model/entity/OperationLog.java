package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import net.qrxa.model.enums.BusinessType;
import net.qrxa.model.enums.OperationLogStatus;
import net.qrxa.model.enums.OperatorType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@TableName("sys_operation_log")
@Schema(description = "操作日志记录")
public class OperationLog{
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "操作模块")
    private String title;

    @Schema(description = "业务类型")
    private BusinessType businessType;

    @Schema(description = "方法名称")
    private String method;

    @Schema(description = "请求方式")
    private String requestMethod;

    @Schema(description = "请求URL")
    private String requestUrl;

    @Schema(description = "请求参数")
    private String requestParam;

    @Schema(description = "返回参数")
    private String responseResult;

    @Schema(description = "操作状态（0正常 1异常）")
    private OperationLogStatus status;

    @Schema(description = "错误消息")
    private String errorMsg;

    @Schema(description = "操作类型")
    private OperatorType operatorType;

    @Schema(description = "操作人员")
    private String operName;

    @Schema(description = "主机地址")
    private String operIp;

    @Schema(description = "操作地点")
    private String operLocation;

    @Schema(description = "操作时间")
    private Date operTime;

    @Schema(description = "链路ID")
    private String traceId;
} 