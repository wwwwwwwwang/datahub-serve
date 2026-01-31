package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;
import net.qrxa.model.enums.TranslatorType;

import java.util.Date;

/**
 * 模型信息响应对象
 * 用于返回模型详细信息给前端
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "模型信息响应")
public class ModelResponse {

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

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新人")
    private Long updateBy;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "版本号")
    private Integer version;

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
