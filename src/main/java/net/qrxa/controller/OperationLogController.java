package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.dto.OperationLogDTO;
import net.qrxa.model.entity.OperationLog;
import net.qrxa.service.OperationLogService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "操作日志管理", description = "提供操作日志相关接口")
@RestController
@RequestMapping("/operationLogs")
@RequiredArgsConstructor
public class OperationLogController extends BaseController {

    private final OperationLogService operationLogService;

    @Operation(summary = "分页查询操作日志")
    @GetMapping("/page")
    public Result<Page<OperationLog>> page(
            @Parameter(description = "分页参数") Page<OperationLog> page,
            @Parameter(description = "查询条件") @Validated OperationLogDTO dto) {
        // 执行分页查询
        Page<OperationLog> result = operationLogService.page(page, dto);
        return Result.buildSuccess(result);
    }

    @Operation(summary = "清空操作日志")
    @Log(title = "操作日志")
    @DeleteMapping("/clean")
    public Result<Void> clean() {
        operationLogService.cleanOperationLog();
        return Result.buildSuccess();
    }
}