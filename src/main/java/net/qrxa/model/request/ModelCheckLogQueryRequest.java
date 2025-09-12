package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 模型检测记录查询请求
 * 用于模型检测记录列表查询的参数封装
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "模型检测记录查询请求")
public class ModelCheckLogQueryRequest {

    @Schema(description = "模型名称", example = "yolov8n.pt")
    private String modelName;

    @Schema(description = "模型路径", example = "/models/yolov8n.pt")
    private String modelPath;

    @Schema(description = "开始时间", example = "2024-01-01 00:00:00")
    private LocalDateTime startTime;

    @Schema(description = "结束时间", example = "2024-01-31 23:59:59")
    private LocalDateTime endTime;
}
