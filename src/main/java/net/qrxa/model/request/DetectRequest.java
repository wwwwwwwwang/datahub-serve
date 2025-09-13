package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @ClassName DetectRequest
 * @Desc 模型检测请求参数
 * @Author wangjian
 * @Date 2025/9/8 17:29
 * @Version 1.0
 **/
@Data
@Schema(description = "模型检测请求参数")
public class DetectRequest {
    /**
     * 模型路径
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
}
