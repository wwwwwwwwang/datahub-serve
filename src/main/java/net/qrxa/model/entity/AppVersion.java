package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;
import net.qrxa.model.enums.Platform;
import net.qrxa.model.enums.VersionStatus;

import java.time.LocalDateTime;

/**
 * @ClassName AppVersion
 * @Desc 应用版本管理信息
 * @Author wangjian
 * @Date 2024/01/01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_app_version")
@Schema(description = "应用版本管理信息")
public class AppVersion extends BaseEntity {

    /**
     * 平台类型，0=Android/ 1=iOS
     */
    @Schema(description = "平台类型", example = "0")
    private Platform platform;

    /**
     * 用户端版本号
     */
    @Schema(description = "用户端版本号", example = "1.0.0")
    private String appVersion;

    /**
     * 最低支持版本号
     */
    @Schema(description = "最低支持版本号", example = "1.0.0")
    private String minSupportedVersion;

    /**
     * 更新下载地址
     */
    @Schema(description = "更新下载地址", example = "https://example.com/app-v1.0.0.apk")
    private String downloadUrl;

    /**
     * 是否强制更新，0=否，1=是
     */
    @Schema(description = "是否强制更新", example = "0")
    private Boolean forceUpdate;

    /**
     * 版本更新说明
     */
    @Schema(description = "版本更新说明", example = "1. 修复已知问题\n2. 优化用户体验")
    private String releaseNotes;

    /**
     * 状态，1=上线，0=下线/隐藏
     */
    @Schema(description = "状态", example = "1")
    private VersionStatus status;

    /**
     * 版本上线时间
     */
    @Schema(description = "版本上线时间", example = "2024-01-01 10:00:00")
    private LocalDateTime publishTime;

    /**
     * 可回滚版本号
     */
    @Schema(description = "可回滚版本号", example = "0.9.0")
    private String rollbackVersion;
}
