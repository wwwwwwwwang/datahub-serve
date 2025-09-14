package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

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

    @NotBlank(message = "模型名称不能为空")
    @Size(min = 1, max = 100, message = "模型名称长度必须在1-100个字符之间")
    @Schema(description = "检测模型名称", example = "yolov8n.pt")
    private String name;

    @NotBlank(message = "模型路径不能为空")
    @Size(max = 500, message = "模型路径长度不能超过500个字符")
    @Schema(description = "模型路径", example = "/models/yolov8n.pt")
    private String path;

    @Size(max = 1000, message = "模型描述长度不能超过1000个字符")
    @Schema(description = "模型描述", example = "YOLOv8目标检测模型")
    private String description;

    @Schema(description = "模型输入类型", example = "2")
    private DataType inputType;

    @Schema(description = "模型输出类型", example = "1")
    private DataType outputType;

    @Size(max = 2000, message = "系统提示词长度不能超过2000个字符")
    @Schema(description = "系统提示词", example = "你是一个专业的图像分析助手")
    private String systemPrompt;

    @Size(max = 2000, message = "图片提示词长度不能超过2000个字符")
    @Schema(description = "图片提示词", example = "请分析这张图片中的目标")
    private String imagePrompt;

    @Schema(description = "模型状态", example = "ONLINE")
    private ModelStatus status;
}