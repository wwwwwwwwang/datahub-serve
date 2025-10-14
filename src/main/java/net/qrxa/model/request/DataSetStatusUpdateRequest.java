package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.Status;

import javax.validation.constraints.NotNull;

/**
 * 数据集状态更新请求
 * 用于更新数据集状态的参数封装
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据集状态更新请求")
public class DataSetStatusUpdateRequest {

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "数据集ID", example = "1", required = true)
    private Long id;

    @NotNull(message = "数据集状态不能为空")
    @Schema(description = "数据集状态", example = "ENABLED", required = true)
    private Status status;
}

