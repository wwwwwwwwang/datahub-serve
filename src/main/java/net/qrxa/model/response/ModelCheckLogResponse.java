package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 模型检测记录响应对象
 * 用于返回模型检测记录详细信息
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "模型检测记录响应")
public class ModelCheckLogResponse {

    @Schema(description = "记录ID", example = "1")
    private Long id;

    @Schema(description = "模型名称", example = "yolov8n.pt")
    private String modelName;

    @Schema(description = "模型路径", example = "/models/yolov8n.pt")
    private String modelPath;

    @Schema(description = "输入", example = "{\"image\": \"base64_data\"}")
    private String input;

    @Schema(description = "输出", example = "{\"detections\": [{\"class\": \"person\", \"confidence\": 0.95}]}")
    private String output;

    @Schema(description = "检测结果图片", example = "/results/result_20240101_123456.jpg")
    private String resultImage;

    @Schema(description = "创建时间", example = "2024-01-01 10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 10:00:00")
    private LocalDateTime updateTime;
}
