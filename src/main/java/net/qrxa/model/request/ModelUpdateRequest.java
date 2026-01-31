package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;
import net.qrxa.model.enums.TranslatorType;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 模型更新请求
 * 用于更新模型信息的参数封装
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "模型更新请求")
public class ModelUpdateRequest {

    @NotNull(message = "模型ID不能为空")
    @Schema(description = "模型ID", example = "1")
    private Long id;

    @Size(min = 1, max = 100, message = "模型名称长度必须在{min}-{max}个字符之间")
    @Schema(description = "检测模型名称", example = "yolov8n.pt")
    private String name;

    @Size(max = 500, message = "模型路径长度不能超过{max}个字符")
    @Schema(description = "模型路径", example = "/models/yolov8n.pt")
    private String path;

    @Size(max = 1000, message = "模型描述长度不能超过{max}个字符")
    @Schema(description = "模型描述", example = "YOLOv8目标检测模型")
    private String description;

    @Schema(description = "模型输入类型", example = "2")
    private DataType inputType;

    @Schema(description = "模型输出类型", example = "1")
    private DataType outputType;

    @Size(max = 2000, message = "系统提示词长度不能超过{max}个字符")
    @Schema(description = "系统提示词", example = "你是一个专业的图像分析助手")
    private String systemPrompt;

    @Size(max = 2000, message = "图片提示词长度不能超过{max}个字符")
    @Schema(description = "图片提示词", example = "请分析这张图片中的目标")
    private String imagePrompt;

    @Schema(description = "模型状态", example = "ONLINE")
    private ModelStatus status;

    @Size(max = 500, message = "模型标签长度不能超过{max}个字符")
    @Schema(description = "模型标签特征", example = "目标检测,YOLOv8,高精度")
    private String features;

    @Schema(description = "翻译器类型", example = "YOLO_V8")
    private TranslatorType translatorType;

    @Schema(description = "模型输入宽度", example = "640")
    private Integer inputWidth;

    @Schema(description = "模型输入高度", example = "640")
    private Integer inputHeight;

    @Schema(description = "归一化均值JSON", example = "[0.485, 0.456, 0.406]")
    private String inputMean;

    @Schema(description = "归一化标准差JSON", example = "[0.229, 0.224, 0.225]")
    private String inputStd;

    @Schema(description = "置信度阈值", example = "0.4")
    private Float confThreshold;

    @Schema(description = "NMS阈值", example = "0.45")
    private Float nmsThreshold;

    @Schema(description = "类别标签JSON", example = "[\"health\", \"disease\"]")
    private String classLabels;
}
