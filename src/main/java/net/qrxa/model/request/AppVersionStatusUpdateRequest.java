package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.VersionStatus;

import javax.validation.constraints.NotNull;

/**
 * 应用版本状态更新请求
 * 用于更新应用版本状态
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "应用版本状态更新请求")
public class AppVersionStatusUpdateRequest {

    @NotNull(message = "版本ID不能为空")
    @Schema(description = "版本ID", example = "1")
    private Long id;

    @NotNull(message = "版本状态不能为空")
    @Schema(description = "版本状态", example = "1")
    private VersionStatus status;
}
