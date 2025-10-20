package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.DataItem;
import net.qrxa.model.request.DataItemCreateRequest;
import net.qrxa.model.request.DataItemQueryRequest;
import net.qrxa.model.request.DataItemUpdateRequest;
import net.qrxa.model.response.DataItemDetailResponse;
import net.qrxa.service.DataItemService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据项管理控制器
 * 提供数据项相关的接口
 * 包括数据项的CRUD操作和字段值管理
 *
 * @date 2024/01/01
 */
@Tag(name = "数据项管理", description = "提供数据项管理相关接口")
@RestController
@RequestMapping("/data-items")
@RequiredArgsConstructor
public class DataItemController extends BaseController {

    private final DataItemService dataItemService;

    @Operation(summary = "创建数据项", description = "创建新的数据项及其字段值")
    @PostMapping("/create")
    @Log(title = "创建数据项")
    public Result<Void> createDataItem(@Validated @RequestBody DataItemCreateRequest request) {
        dataItemService.createDataItem(request);
        return success("数据项创建成功");
    }

    @Operation(summary = "更新数据项", description = "更新数据项信息及其字段值")
    @PutMapping("/update")
    @Log(title = "更新数据项")
    public Result<Void> updateDataItem(@Validated @RequestBody DataItemUpdateRequest request) {
        dataItemService.updateDataItem(request);
        return success("数据项更新成功");
    }

    @Operation(
            summary = "获取数据项详情",
            description = "根据ID获取数据项详情及其字段值。返回的字段值列表包含字段ID、字段名称、字段编码和字段值，前端无需额外查询字段信息"
    )
    @GetMapping("/detail/{id}")
    public Result<DataItemDetailResponse> getDataItem(@Parameter(description = "数据项ID") @PathVariable Long id) {
        DataItemDetailResponse dataItem = dataItemService.getDataItemDetail(id);
        return success(dataItem);
    }

    @Operation(summary = "分页查询数据项", description = "根据数据集ID分页查询数据项列表")
    @GetMapping("/page")
    public Result<Page<DataItem>> pageDataItems(
            @Parameter(description = "分页参数") Page<DataItem> page,
            @Parameter(description = "查询条件") @Validated DataItemQueryRequest request) {
        Page<DataItem> result = dataItemService.pageDataItems(page, request);
        return success(result);
    }

    @Operation(summary = "根据数据集ID获取数据项", description = "获取指定数据集下的所有数据项")
    @GetMapping("/dataset/{dataSetId}")
    public Result<List<DataItem>> getDataItemsByDataSet(
            @Parameter(description = "数据集ID") @PathVariable Long dataSetId) {
        List<DataItem> dataItems = dataItemService.getByDataSetId(dataSetId);
        return success(dataItems);
    }

    @Operation(summary = "删除数据项", description = "根据ID删除数据项及其字段值")
    @DeleteMapping("/delete/{id}")
    @Log(title = "删除数据项")
    public Result<Void> deleteDataItem(@Parameter(description = "数据项ID") @PathVariable Long id) {
        dataItemService.deleteDataItem(id);
        return success("数据项删除成功");
    }

    @Operation(summary = "统计数据项数量", description = "统计指定数据集下的数据项数量")
    @GetMapping("/count/{dataSetId}")
    public Result<Long> countDataItems(
            @Parameter(description = "数据集ID", required = true) @PathVariable Long dataSetId) {
        Long count = dataItemService.countByDataSetId(dataSetId);
        return success(count);
    }
}
