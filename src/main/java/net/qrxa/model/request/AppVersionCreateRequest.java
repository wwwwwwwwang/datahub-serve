package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.framework.common.annotation.VersionFormat;
import net.qrxa.model.enums.Platform;
import net.qrxa.model.enums.VersionStatus;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 应用版本创建请求
 * 用于创建应用版本信息
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "应用版本创建请求")
public class AppVersionCreateRequest {

    @NotNull(message = "平台类型不能为空")
    @Schema(description = "平台类型", example = "0")
    private Platform platform;

    @NotBlank(message = "版本号不能为空")
    @Size(max = 20, message = "版本号长度不能超过{max}个字符")
    @VersionFormat(message = "版本号格式不正确，应为x.y格式（如：1.0, 2.1）")
    @Schema(description = "用户端版本号", example = "1.0")
    private String appVersion;

    @NotBlank(message = "最低支持版本号不能为空")
    @Size(max = 20, message = "最低支持版本号长度不能超过{max}个字符")
    @VersionFormat(message = "最低支持版本号格式不正确，应为x.y格式（如：1.0, 2.1）")
    @Schema(description = "最低支持版本号", example = "1.0")
    private String minSupportedVersion;

    @NotBlank(message = "下载地址不能为空")
    @Size(max = 255, message = "下载地址长度不能超过{max}个字符")
    @Schema(description = "更新下载地址", example = "https://example.com/app-v1.0.0.apk")
    private String downloadUrl;

    @Schema(description = "是否强制更新", example = "false")
    private Boolean forceUpdate = false;

    @Size(max = 2000, message = "版本更新说明长度不能超过{max}个字符")
    @Schema(description = "版本更新说明", example = "1. 修复已知问题\n2. 优化用户体验")
    private String releaseNotes;

    @Schema(description = "状态", example = "1")
    private VersionStatus status = VersionStatus.ONLINE;

    @Schema(description = "版本上线时间", example = "2024-01-01 10:00:00")
    private LocalDateTime publishTime;

    @Size(max = 20, message = "回滚版本号长度不能超过{max}个字符")
    @Schema(description = "可回滚版本号", example = "0.9.0")
    private String rollbackVersion;
}
