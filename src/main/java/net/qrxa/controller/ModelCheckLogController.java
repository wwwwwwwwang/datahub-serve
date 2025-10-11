package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.ModelCheckLog;
import net.qrxa.model.request.ModelCheckLogQueryRequest;
import net.qrxa.model.response.ModelCheckLogResponse;
import net.qrxa.service.ModelCheckLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 模型检测记录控制器
 * 提供模型检测记录相关的接口
 * 包括基本的CRUD操作
 *
 * @date 2024/01/01
 */
@Tag(name = "模型检测记录管理", description = "提供模型检测记录相关接口")
@RestController
@RequestMapping("/model-check-logs")
@RequiredArgsConstructor
public class ModelCheckLogController extends BaseController {

    private final ModelCheckLogService modelCheckLogService;

    /**
     * 分页查询模型检测记录列表
     */
    @Operation(summary = "分页查询模型检测记录列表", description = "支持按模型名称、路径、时间等条件查询")
    @GetMapping("/page")
    public Result<Page<ModelCheckLog>> page(
            @Parameter(description = "分页参数") Page<ModelCheckLog> page,
            @Parameter(description = "查询条件") ModelCheckLogQueryRequest queryRequest) {
        return success(modelCheckLogService.pageModelCheckLogs(page, queryRequest));
    }

    /**
     * 获取模型检测记录详情
     */
    @Operation(summary = "获取模型检测记录详情", description = "根据记录ID获取详细信息")
    @GetMapping("/detail/{id}")
    public Result<ModelCheckLogResponse> getById(
            @Parameter(description = "记录ID") @PathVariable Long id) {
        return success(modelCheckLogService.getModelCheckLogById(id));
    }
}
