package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;

/**
 * 模型信息数据传输对象
 * 用于模型信息的创建和更新
 * 包含数据验证规则
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "模型信息传输对象")
public class ModelDTO {

    @Schema(description = "模型ID")
    private Long id;

    @Schema(description = "检测模型名称", example = "yolov8n.pt")
    private String name;

    @Schema(description = "模型路径", example = "/models/yolov8n.pt")
    private String path;

    @Schema(description = "模型描述", example = "YOLOv8目标检测模型")
    private String description;

    @Schema(description = "模型输入类型", example = "2")
    private DataType inputType;

    @Schema(description = "模型输出类型", example = "1")
    private DataType outputType;

    @Schema(description = "系统提示词", example = "你是一个专业的图像分析助手")
    private String systemPrompt;

    @Schema(description = "图片提示词", example = "请分析这张图片中的目标")
    private String imagePrompt;

    @Schema(description = "模型状态", example = "ONLINE")
    private ModelStatus status;
}