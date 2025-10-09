package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.framework.common.annotation.VersionFormat;
import net.qrxa.model.enums.Platform;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * APP版本检测请求
 * 用于版本检测接口的参数封装
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "APP版本检测请求")
public class AppVersionCheckRequest {

    @NotNull(message = "平台类型不能为空")
    @Schema(description = "平台类型", example = "0")
    private Platform platform;

    @NotBlank(message = "当前版本号不能为空")
    @VersionFormat(message = "当前版本号格式不正确，应为x.y格式（如：1.0, 2.1）")
    @Schema(description = "当前版本号", example = "1.0")
    private String currentVersion;
}
