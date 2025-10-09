package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.framework.common.annotation.VersionFormat;
import net.qrxa.model.enums.Platform;
import net.qrxa.model.enums.VersionStatus;

/**
 * 应用版本查询请求
 * 用于应用版本列表查询的参数封装
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "应用版本查询请求")
public class AppVersionQueryRequest {

    @Schema(description = "平台类型", example = "0")
    private Platform platform;

    @VersionFormat(message = "版本号格式不正确，应为x.y格式（如：1.0, 2.1）")
    @Schema(description = "版本号", example = "1.0")
    private String appVersion;

    @Schema(description = "状态", example = "1")
    private VersionStatus status;
}
