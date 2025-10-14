package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.dto.DataSetDTO;
import net.qrxa.model.entity.DataSet;
import net.qrxa.model.request.DataSetCreateRequest;
import net.qrxa.model.request.DataSetQueryRequest;
import net.qrxa.model.request.DataSetStatusUpdateRequest;
import net.qrxa.model.request.DataSetUpdateRequest;
import net.qrxa.service.DataSetService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据集管理控制器
 * 提供数据集相关的接口
 * 包括数据集的CRUD操作
 *
 * @date 2024/01/01
 */
@Tag(name = "数据集管理", description = "提供数据集管理相关接口")
@RestController
@RequestMapping("/data-sets")
@RequiredArgsConstructor
public class DataSetController extends BaseController {

    private final DataSetService dataSetService;

    @Operation(summary = "创建数据集", description = "创建新的数据集")
    @PostMapping("/create")
    @Log(title = "创建数据集")
    public Result<Void> createDataSet(@Validated @RequestBody DataSetCreateRequest request) {
        dataSetService.createDataSet(request);
        return success("数据集创建成功");
    }

    @Operation(summary = "更新数据集", description = "更新数据集信息")
    @PutMapping("/update")
    @Log(title = "更新数据集")
    public Result<Void> updateDataSet(@Validated @RequestBody DataSetUpdateRequest request) {
        dataSetService.updateDataSet(request);
        return success("数据集更新成功");
    }

    @Operation(summary = "获取数据集详情", description = "根据ID获取数据集详情")
    @GetMapping("/detail/{id}")
    public Result<DataSetDTO> getDataSet(@PathVariable @Parameter(description = "数据集ID") Long id) {
        DataSetDTO dataSet = dataSetService.getDataSetById(id);
        return success(dataSet);
    }

    @Operation(summary = "分页查询数据集", description = "分页查询数据集列表")
    @GetMapping("/page")
    public Result<Page<DataSetDTO>> pageDataSets(
            @Parameter(description = "分页参数") Page<DataSet> page,
            @Parameter(description = "查询条件") DataSetQueryRequest request) {
        Page<DataSetDTO> result = dataSetService.pageDataSets(page, request);
        return success(result);
    }

    @Operation(summary = "获取所有数据集", description = "获取所有数据集列表")
    @GetMapping("/all")
    public Result<List<DataSetDTO>> getAllDataSets() {
        List<DataSetDTO> dataSets = dataSetService.getAllDataSets();
        return success(dataSets);
    }

    @Operation(summary = "更新数据集状态", description = "启用或禁用数据集")
    @PutMapping("/status")
    @Log(title = "更新数据集状态")
    public Result<Void> updateStatus(
            @Parameter(description = "数据集状态更新请求") @Validated @RequestBody DataSetStatusUpdateRequest request) {
        dataSetService.updateStatus(request.getId(), request.getStatus());
        return success(String.format("数据集%s成功", request.getStatus().getDesc()));
    }

    @Operation(summary = "删除数据集", description = "根据ID删除数据集")
    @DeleteMapping("/delete/{id}")
    @Log(title = "删除数据集")
    public Result<Void> deleteDataSet(@PathVariable @Parameter(description = "数据集ID") Long id) {
        dataSetService.deleteDataSet(id);
        return success("数据集删除成功");
    }

}
