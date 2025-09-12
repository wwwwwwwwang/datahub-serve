package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.ModelStatus;

import javax.validation.constraints.NotNull;

/**
 * 模型状态更新请求
 * 用于更新模型状态的参数封装
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "模型状态更新请求")
public class ModelStatusUpdateRequest {

    @NotNull(message = "模型ID不能为空")
    @Schema(description = "模型ID", example = "1")
    private Long id;

    @NotNull(message = "模型状态不能为空")
    @Schema(description = "模型状态", example = "ONLINE")
    private ModelStatus status;
}
