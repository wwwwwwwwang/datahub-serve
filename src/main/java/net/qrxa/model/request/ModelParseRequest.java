package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * 模型解析请求
 *
 * @author wangjian
 * @date 2026/01/31
 */
@Data
@Schema(description = "模型解析请求")
public class ModelParseRequest {

    /**
     * 模型文件路径 (上传后的相对路径)
     */
    @Schema(description = "模型文件路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "models/yolov8n.onnx")
    @NotEmpty(message = "模型路径不能为空")
    private String modelPath;
}
