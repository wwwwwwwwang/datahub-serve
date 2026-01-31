package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;
import net.qrxa.model.enums.TranslatorType;

/**
 * 模型查询请求
 * 用于模型列表查询的参数封装
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "模型查询请求")
public class ModelQueryRequest {

    @Schema(description = "模型名称", example = "yolov8")
    private String name;

    @Schema(description = "模型输入类型", example = "2")
    private DataType inputType;

    @Schema(description = "模型输出类型", example = "1")
    private DataType outputType;

    @Schema(description = "模型状态", example = "ONLINE")
    private ModelStatus status;

    @Schema(description = "模型标签特征，支持模糊查询", example = "目标检测")
    private String features;

    @Schema(description = "翻译器类型", example = "YOLO_V8")
    private TranslatorType translatorType;
}
