package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.Platform;
import net.qrxa.model.enums.VersionStatus;

import java.time.LocalDateTime;

/**
 * 应用版本信息响应对象
 * 用于返回应用版本详细信息
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "应用版本信息响应")
public class AppVersionResponse {

    @Schema(description = "版本ID", example = "1")
    private Long id;

    @Schema(description = "平台类型", example = "0")
    private Platform platform;

    @Schema(description = "用户端版本号", example = "1.0.0")
    private String appVersion;

    @Schema(description = "最低支持版本号", example = "1.0.0")
    private String minSupportedVersion;

    @Schema(description = "更新下载地址", example = "https://example.com/app-v1.0.0.apk")
    private String downloadUrl;

    @Schema(description = "是否强制更新", example = "false")
    private Boolean forceUpdate;

    @Schema(description = "版本更新说明", example = "1. 修复已知问题\n2. 优化用户体验")
    private String releaseNotes;

    @Schema(description = "状态", example = "1")
    private VersionStatus status;

    @Schema(description = "版本上线时间", example = "2024-01-01 10:00:00")
    private LocalDateTime publishTime;

    @Schema(description = "可回滚版本号", example = "0.9.0")
    private String rollbackVersion;

    @Schema(description = "创建时间", example = "2024-01-01 10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 10:00:00")
    private LocalDateTime updateTime;
}
