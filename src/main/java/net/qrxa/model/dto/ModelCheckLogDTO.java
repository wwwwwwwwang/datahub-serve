package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 模型检测记录DTO
 * 用于数据传输
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "模型检测记录信息")
public class ModelCheckLogDTO {

    @NotBlank(message = "模型名称不能为空")
    @Size(max = 255, message = "模型名称长度不能超过255个字符")
    @Schema(description = "模型名称", example = "yolov8n.pt")
    private String modelName;

    @NotBlank(message = "模型路径不能为空")
    @Size(max = 255, message = "模型路径长度不能超过255个字符")
    @Schema(description = "模型路径", example = "/models/yolov8n.pt")
    private String modelPath;

    @Schema(description = "输入", example = "{\"image\": \"base64_data\"}")
    private String input;

    @Schema(description = "输出", example = "{\"detections\": [{\"class\": \"person\", \"confidence\": 0.95}]}")
    private String output;

    @Size(max = 255, message = "检测结果图片路径长度不能超过255个字符")
    @Schema(description = "检测结果图片", example = "/results/result_20240101_123456.jpg")
    private String resultImage;
}
