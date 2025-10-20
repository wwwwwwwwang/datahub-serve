package net.qrxa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.request.DataSetFieldAddRequest;
import net.qrxa.model.request.DataSetFieldRemoveRequest;
import net.qrxa.model.request.DataSetFieldUpdateRequest;
import net.qrxa.service.DataSetFieldService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据集字段管理控制器
 * 提供数据集与字段关联关系的管理接口
 * 支持穿梭框组件的增删查操作
 *
 * @date 2024/01/01
 */
@Tag(name = "数据集字段管理", description = "提供数据集字段管理相关接口")
@RestController
@RequestMapping("/data-set-fields")
@RequiredArgsConstructor
public class DataSetFieldController extends BaseController {

    private final DataSetFieldService dataSetFieldService;

    @Operation(summary = "获取数据集的字段列表",
            description = "返回数据集已关联的字段详细信息，优先使用数据集字段配置覆盖全局字段配置")
    @GetMapping("/dataset/{dataSetId}")
    public Result<List<DataField>> getFieldsByDataSetId(
            @Parameter(description = "数据集ID", required = true) @PathVariable Long dataSetId) {
        List<DataField> fields = dataSetFieldService.getByDataSetId(dataSetId);
        return success(fields);
    }

    @Operation(summary = "添加字段到数据集",
            description = "支持单个或批量添加字段到数据集")
    @PostMapping("/add")
    @Log(title = "添加字段到数据集")
    public Result<Void> addFields(@Validated @RequestBody DataSetFieldAddRequest request) {
        dataSetFieldService.addFields(request);
        return success("添加字段成功");
    }

    @Operation(summary = "从数据集移除字段",
            description = "支持单个或批量从数据集移除字段")
    @PostMapping("/remove")
    @Log(title = "从数据集移除字段")
    public Result<Void> removeFields(@Validated @RequestBody DataSetFieldRemoveRequest request) {
        dataSetFieldService.removeFields(request);
        return success("移除字段成功");
    }

    @Operation(summary = "更新数据集字段配置",
            description = "更新指定字段在数据集中的配置信息，包括是否必填、排序、默认值、备注等")
    @PutMapping("/update")
    @Log(title = "更新数据集字段配置")
    public Result<Void> updateFieldConfig(@Validated @RequestBody DataSetFieldUpdateRequest request) {
        dataSetFieldService.updateFieldConfig(request);
        return success("更新字段配置成功");
    }
}
