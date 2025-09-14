package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 保存检测记录请求参数
 * 用于前端手动保存检测记录
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "保存检测记录请求参数")
public class SaveDetectLogRequest {

    /**
     * 模型ID
     */
    @NotNull(message = "模型ID不能为空")
    @Schema(description = "模型ID")
    private Long modelId;

    /**
     * 检测图片路径
     */
    @NotBlank(message = "检测图片路径不能为空")
    @Schema(description = "检测图片路径")
    private String imgPath;

    /**
     * 检测结果JSON字符串
     */
    @NotBlank(message = "检测结果不能为空")
    @Schema(description = "检测结果JSON字符串")
    private String detectResult;

    /**
     * 结果图片路径（可选）
     */
    @Schema(description = "结果图片路径")
    private String resultImagePath;
}
