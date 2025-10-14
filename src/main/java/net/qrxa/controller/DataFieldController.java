package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.request.DataFieldCreateRequest;
import net.qrxa.model.request.DataFieldQueryRequest;
import net.qrxa.model.request.DataFieldUpdateRequest;
import net.qrxa.service.DataFieldService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字段管理控制器
 * 提供数据字段相关的接口
 * 包括数据字段的CRUD操作和类型管理
 *
 * @date 2024/01/01
 */
@Tag(name = "数据字段管理", description = "提供数据字段管理相关接口")
@RestController
@RequestMapping("/data-fields")
@RequiredArgsConstructor
public class DataFieldController extends BaseController {

    private final DataFieldService dataFieldService;

    @Operation(summary = "创建数据字段", description = "创建新的数据字段")
    @PostMapping("/create")
    @Log(title = "创建数据字段")
    public Result<Void> createDataField(@Validated @RequestBody DataFieldCreateRequest request) {
        dataFieldService.createDataField(request);
        return success("数据字段创建成功");
    }

    @Operation(summary = "更新数据字段", description = "更新数据字段信息")
    @PutMapping("/update")
    @Log(title = "更新数据字段")
    public Result<Void> updateDataField(@Validated @RequestBody DataFieldUpdateRequest request) {
        dataFieldService.updateDataField(request);
        return success("数据字段更新成功");
    }

    @Operation(summary = "获取数据字段详情", description = "根据ID获取数据字段详情")
    @GetMapping("/detail/{id}")
    public Result<DataField> getDataField(@Parameter(description = "字段ID") @PathVariable Long id) {
        DataField dataField = dataFieldService.getDataFieldById(id);
        return success(dataField);
    }

    @Operation(summary = "分页查询数据字段", description = "分页查询数据字段列表")
    @GetMapping("/page")
    public Result<Page<DataField>> pageDataFields(
            @Parameter(description = "分页参数") Page<DataField> page,
            @Parameter(description = "查询条件") DataFieldQueryRequest request) {
        Page<DataField> result = dataFieldService.pageDataFields(page, request);
        return success(result);
    }

    @Operation(summary = "获取所有数据字段", description = "获取所有数据字段列表")
    @GetMapping("/all")
    public Result<List<DataField>> getAllDataFields() {
        List<DataField> dataFields = dataFieldService.getAllDataFields();
        return success(dataFields);
    }

    @Operation(summary = "删除数据字段", description = "根据ID删除数据字段")
    @DeleteMapping("/delete/{id}")
    @Log(title = "删除数据字段")
    public Result<Void> deleteDataField(@Parameter(description = "字段ID") @PathVariable Long id) {
        dataFieldService.deleteDataField(id);
        return success("数据字段删除成功");
    }

}
