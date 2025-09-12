package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * APP版本检测响应对象
 * 用于返回版本检测结果
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "APP版本检测响应")
public class AppVersionCheckResponse {

    @Schema(description = "是否有新版本", example = "true")
    private Boolean hasNewVersion;

    @Schema(description = "是否需要强制更新", example = "false")
    private Boolean forceUpdate;

    @Schema(description = "最新版本号", example = "1.0.1")
    private String latestVersion;

    @Schema(description = "最低支持版本号", example = "1.0.0")
    private String minSupportedVersion;

    @Schema(description = "下载地址", example = "https://example.com/app-v1.0.1.apk")
    private String downloadUrl;

    @Schema(description = "版本更新说明", example = "1. 修复已知问题\n2. 优化用户体验")
    private String releaseNotes;

    @Schema(description = "检测结果描述", example = "发现新版本")
    private String message;
}
