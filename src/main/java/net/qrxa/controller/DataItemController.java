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
import net.qrxa.model.request.DataItemImportConfirmRequest;
import net.qrxa.model.request.DataItemQueryRequest;
import net.qrxa.model.request.DataItemUpdateRequest;
import net.qrxa.model.response.DataItemDetailResponse;
import net.qrxa.model.response.DataItemImportPreviewResponse;
import net.qrxa.model.response.DataItemImportResultResponse;
import net.qrxa.service.DataItemService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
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

    @Operation(
            summary = "生成导入模板",
            description = "根据数据集ID查询关联的字段，生成Excel导入模板。模板包含所有字段列，必填字段会在表头标注"
    )
    @GetMapping("/import/template/{dataSetId}")
    public void generateImportTemplate(
            @Parameter(description = "数据集ID", required = true) @PathVariable Long dataSetId,
            HttpServletResponse response) {
        dataItemService.generateImportTemplate(dataSetId, response);
    }

    @Operation(
            summary = "预览导入数据",
            description = "上传Excel文件，解析数据并验证字段合法性，返回预览数据供用户确认。" +
                    "系统会自动验证必填字段、字段长度等，并标记错误数据"
    )
    @PostMapping("/import/preview")
    @Log(title = "预览导入数据")
    public Result<DataItemImportPreviewResponse> previewImport(
            @Parameter(description = "数据集ID", required = true) @RequestParam Long dataSetId,
            @Parameter(description = "Excel文件", required = true) @RequestParam("file") MultipartFile file) {
        DataItemImportPreviewResponse response = dataItemService.previewImport(dataSetId, file);
        return success(response);
    }

    @Operation(
            summary = "确认导入数据",
            description = "将用户确认后的数据批量入库。支持对预览数据进行编辑后再导入"
    )
    @PostMapping("/import/confirm")
    @Log(title = "确认导入数据")
    public Result<DataItemImportResultResponse> confirmImport(
            @Validated @RequestBody DataItemImportConfirmRequest request) {
        DataItemImportResultResponse response = dataItemService.confirmImport(request);
        return success(response);
    }

    @Operation(
            summary = "导出数据项",
            description = "根据查询条件导出数据项到Excel。支持导出当前页数据或全部数据。" +
                    "导出条件与分页查询接口保持一致，包括数据集ID、关键词、数据项名称、是否有图片等筛选条件。" +
                    "通过request.exportAll控制导出范围（true=全部，false=当前页，默认false导出当前页）"
    )
    @GetMapping("/export")
    @Log(title = "导出数据项")
    public void exportDataItems(
            @Parameter(description = "分页参数（仅在request.exportAll=false时生效）") Page<DataItem> page,
            @Parameter(description = "查询条件及导出设置") @Validated DataItemQueryRequest request,
            HttpServletResponse response) {
        dataItemService.exportDataItems(page, request, response);
    }
}
