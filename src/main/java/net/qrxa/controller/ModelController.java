package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.common.onnx.entity.ModelResult;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.Model;
import net.qrxa.model.enums.BusinessType;
import net.qrxa.model.request.*;
import net.qrxa.model.response.ModelResponse;
import net.qrxa.service.ModelService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 模型管理控制器
 * 提供模型相关的接口
 * 包括基本的CRUD操作
 *
 * @date 2024/01/01
 */
@Tag(name = "模型管理", description = "提供模型管理相关接口")
@RestController
@RequestMapping("/models")
@RequiredArgsConstructor
public class ModelController extends BaseController {

    private final ModelService modelService;

    @Log(title = "与大模型对话", businessType = BusinessType.OTHER)
    @Operation(summary = "与大模型对话")
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody DetectRequest request) {
        return Result.buildSuccess(modelService.chat(request.getModelId(), request.getImgPath()));
    }

    @Log(title = "模型检测", businessType = BusinessType.OTHER)
    @Operation(summary = "模型检测")
    @PostMapping("/detect")
    public Result<Object> detect(@Valid @RequestBody DetectRequest request) {
        Object result = modelService.detect(request.getModelId(), request.getImgPath());
        return success(result);
    }

    /**
     * 分页查询模型列表
     */
    @Operation(summary = "分页查询模型列表", description = "支持按名称、输入类型、输出类型等条件查询")
    @GetMapping("/page")
    public Result<Page<Model>> page(
            @Parameter(description = "分页参数") Page<Model> page,
            @Parameter(description = "查询条件") ModelQueryRequest queryRequest) {
        return success(modelService.pageModels(page, queryRequest));
    }

    /**
     * 获取模型详情
     */
    @Operation(summary = "获取模型详情", description = "根据模型ID获取详细信息")
    @GetMapping("/detail/{id}")
    public Result<ModelResponse> detail(
            @Parameter(description = "模型ID") @PathVariable Long id) {
        return success(modelService.getModelById(id));
    }

    /**
     * 创建模型
     */
    @Operation(summary = "创建模型", description = "创建新的模型")
    @PostMapping("/create")
    @Log(title = "创建模型")
    public Result<Void> create(
            @Parameter(description = "模型创建请求") @Validated @RequestBody ModelCreateRequest createRequest) {
        modelService.saveModel(createRequest);
        return success("模型创建成功");
    }

    /**
     * 更新模型
     */
    @Operation(summary = "更新模型", description = "更新模型信息")
    @PutMapping("/update")
    @Log(title = "更新模型")
    public Result<Void> update(
            @Parameter(description = "模型更新请求") @Validated @RequestBody ModelUpdateRequest updateRequest) {
        modelService.updateModel(updateRequest);
        return success("模型更新成功");
    }

    /**
     * 删除模型
     */
    @Operation(summary = "删除模型", description = "根据模型ID删除模型")
    @DeleteMapping("/delete/{id}")
    @Log(title = "删除模型")
    public Result<Void> delete(
            @Parameter(description = "模型ID") @PathVariable Long id) {
        modelService.deleteModel(id);
        return success("模型删除成功");
    }

    /**
     * 更新模型状态
     */
    @Operation(summary = "更新模型状态", description = "上线或下线模型")
    @PutMapping("/status")
    @Log(title = "更新模型状态")
    public Result<Void> updateStatus(
            @Parameter(description = "模型状态更新请求") @Validated @RequestBody ModelStatusUpdateRequest request) {
        modelService.updateStatus(request.getId(), request.getStatus());
        return success(String.format("模型%s成功", request.getStatus().getDesc()));
    }

    /**
     * 获取所有上线模型列表
     * 用于检测页面选择模型
     */
    @Operation(summary = "获取上线模型列表", description = "获取所有状态为上线的模型，供检测页面选择使用")
    @GetMapping("/online")
    public Result<List<Model>> getOnlineModels() {
        List<Model> models = modelService.getOnlineModels();
        return success(models);
    }

    /**
     * 手动保存检测记录
     * 由前端触发保存检测记录
     */
    @Log(title = "保存检测记录", businessType = BusinessType.OTHER)
    @Operation(summary = "保存检测记录", description = "手动保存模型检测记录")
    @PostMapping("/save-detect-log")
    public Result<Void> saveDetectLog(@Valid @RequestBody SaveDetectLogRequest saveRequest) {
        modelService.saveDetectLog(saveRequest);
        return success("检测记录保存成功");
    }

    /**
     * 比对推理结果
     * 同时使用 ONNX（旧版）和 DJL（新版）进行推理并对比结果
     */
    @Log(title = "比对推理结果", businessType = BusinessType.OTHER)
    @Operation(summary = "比对推理结果", description = "同时使用 ONNX 和 DJL 进行推理，返回对比结果和性能差异")
    @PostMapping("/compare-detect")
    public Result<net.qrxa.model.response.InferenceCompareResponse> compareDetect(
            @Valid @RequestBody DetectRequest request) {
        return success(modelService.compareDetect(request.getModelId(), request.getImgPath()));
    }
}
