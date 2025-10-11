package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.AppVersion;
import net.qrxa.model.request.*;
import net.qrxa.model.response.AppVersionCheckResponse;
import net.qrxa.model.response.AppVersionResponse;
import net.qrxa.service.AppVersionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 应用版本管理控制器
 * 提供应用版本管理相关的接口
 * 包括基本的CRUD操作
 *
 * @date 2024/01/01
 */
@Tag(name = "应用版本管理", description = "提供应用版本管理相关接口")
@RestController
@RequestMapping("/app-versions")
@RequiredArgsConstructor
public class AppVersionController extends BaseController {

    private final AppVersionService appVersionService;

    /**
     * 分页查询应用版本列表
     */
    @Operation(summary = "分页查询应用版本列表", description = "支持按平台、版本号、状态等条件查询")
    @GetMapping("/page")
    public Result<Page<AppVersion>> page(
            @Parameter(description = "分页参数") Page<AppVersion> page,
            @Parameter(description = "查询条件") AppVersionQueryRequest queryRequest) {
        return success(appVersionService.pageAppVersions(page, queryRequest));
    }

    /**
     * 获取应用版本详情
     */
    @Operation(summary = "获取应用版本详情", description = "根据版本ID获取详细信息")
    @GetMapping("/detail/{id}")
    public Result<AppVersionResponse> getById(
            @Parameter(description = "版本ID") @PathVariable Long id) {
        return success(appVersionService.getAppVersionById(id));
    }

    /**
     * 创建应用版本
     */
    @Operation(summary = "创建应用版本", description = "创建新的应用版本")
    @PostMapping("/create")
    @Log(title = "创建应用版本")
    public Result<Void> create(
            @Parameter(description = "版本创建请求") @Validated @RequestBody AppVersionCreateRequest createRequest) {
        appVersionService.saveAppVersion(createRequest);
        return success("应用版本创建成功");
    }

    /**
     * 更新应用版本
     */
    @Operation(summary = "更新应用版本", description = "更新应用版本信息")
    @PutMapping("/update")
    @Log(title = "更新应用版本")
    public Result<Void> update(
            @Parameter(description = "版本更新请求") @Validated @RequestBody AppVersionUpdateRequest updateRequest) {
        appVersionService.updateAppVersion(updateRequest);
        return success("应用版本更新成功");
    }

    /**
     * 删除应用版本
     */
    @Operation(summary = "删除应用版本", description = "根据版本ID删除应用版本")
    @DeleteMapping("/delete/{id}")
    @Log(title = "删除应用版本")
    public Result<Void> delete(
            @Parameter(description = "版本ID") @PathVariable Long id) {
        appVersionService.deleteAppVersion(id);
        return success("应用版本删除成功");
    }

    /**
     * 更新应用版本状态
     */
    @Operation(summary = "更新应用版本状态", description = "上线或下线应用版本")
    @PutMapping("/status")
    @Log(title = "更新应用版本状态")
    public Result<Void> updateStatus(
            @Parameter(description = "版本状态更新请求") @Validated @RequestBody AppVersionStatusUpdateRequest request) {
        appVersionService.updateStatus(request.getId(), request.getStatus());
        return success(String.format("应用版本%s成功", request.getStatus().getDesc()));
    }

    /**
     * APP版本检测接口
     */
    @Operation(summary = "APP版本检测", description = "供移动端检测版本更新使用")
    @PostMapping("/check")
    public Result<AppVersionCheckResponse> checkVersion(
            @Parameter(description = "版本检测请求") @Validated @RequestBody AppVersionCheckRequest request) {
        AppVersionCheckResponse response = appVersionService.checkVersion(request.getPlatform(), request.getCurrentVersion());
        return success(response);
    }
}