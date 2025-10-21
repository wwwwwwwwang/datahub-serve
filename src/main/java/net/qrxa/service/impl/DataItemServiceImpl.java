package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.CacheConstants;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.excel.listener.DataItemImportListener;
import net.qrxa.framework.common.excel.utils.ExcelUtils;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.framework.config.redis.manager.GenericCacheManager;
import net.qrxa.mapper.DataItemMapper;
import net.qrxa.mapper.DataSetMapper;
import net.qrxa.model.dto.DataItemFieldValueDto;
import net.qrxa.model.entity.*;
import net.qrxa.model.enums.ComponentType;
import net.qrxa.model.request.DataItemCreateRequest;
import net.qrxa.model.request.DataItemImportConfirmRequest;
import net.qrxa.model.request.DataItemQueryRequest;
import net.qrxa.model.request.DataItemUpdateRequest;
import net.qrxa.model.response.DataItemDetailResponse;
import net.qrxa.model.response.DataItemImportPreviewResponse;
import net.qrxa.model.response.DataItemImportResultResponse;
import net.qrxa.model.vo.DataItemImportVO;
import net.qrxa.service.DataItemFieldValueService;
import net.qrxa.service.DataItemService;
import net.qrxa.service.DataSetFieldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 数据项服务实现类
 * 提供数据项管理相关的业务逻辑实现
 *
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataItemServiceImpl extends BaseServiceImpl<DataItemMapper, DataItem> implements DataItemService {

    private final DataItemFieldValueService dataItemFieldValueService;
    private final DataSetFieldService dataSetFieldService;
    private final DataSetMapper dataSetMapper;
    private final GenericCacheManager cacheManager;

    /**
     * 创建数据项
     * 创建数据项及其关联的字段值
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDataItem(DataItemCreateRequest request) {
        DataItem dataItem = new DataItem();
        BeanUtil.copyProperties(request, dataItem);

        this.save(dataItem, true);

        // 如果提供了字段值则保存
        if (CollUtil.isNotEmpty(request.getFieldValues())) {
            saveFieldValues(dataItem.getId(), request.getDataSetId(), request.getFieldValues());
        }

        log.info("创建数据项成功: {}", dataItem.getName());
    }

    /**
     * 更新数据项
     * 更新数据项及其关联的字段值
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDataItem(DataItemUpdateRequest request) {
        ServiceAssert.notNull(request.getId(), "数据项ID不能为空");

        DataItem existingItem = this.getById(request.getId());
        ServiceAssert.notNull(existingItem, "数据项不存在");

        BeanUtil.copyProperties(request, existingItem, "id", "createBy", "createTime");
        this.updateById(existingItem, true);

        // 删除现有字段值并保存新的字段值
        dataItemFieldValueService.deleteByDataItemId(request.getId());
        if (CollUtil.isNotEmpty(request.getFieldValues())) {
            saveFieldValues(request.getId(), request.getDataSetId(), request.getFieldValues());
        }

        log.info("更新数据项成功: {}", existingItem.getName());
    }

    /**
     * 根据ID获取数据项详情
     * 包括所有关联的字段值
     */
    @Override
    public DataItemCreateRequest getDataItemById(Long id) {
        DataItem dataItem = this.getById(id);
        ServiceAssert.notNull(dataItem, "数据项不存在");

        DataItemCreateRequest result = new DataItemCreateRequest();
        BeanUtil.copyProperties(dataItem, result);

        // 获取字段值
        List<DataItemFieldValue> fieldValues = dataItemFieldValueService.getByDataItemId(id);
        Map<Long, String> fieldValueMap = fieldValues.stream()
                .collect(Collectors.toMap(DataItemFieldValue::getFieldId, DataItemFieldValue::getValue));
        result.setFieldValues(fieldValueMap);

        return result;
    }

    /**
     * 根据ID获取数据项详情（包含完整的字段信息）
     * 一次性返回数据项的所有信息，包括字段ID、字段名称、字段编码和字段值
     * 避免前端需要额外调用接口查询字段信息
     */
    @Override
    public DataItemDetailResponse getDataItemDetail(Long id) {
        // 1. 获取数据项基本信息
        DataItem dataItem = this.getById(id);
        ServiceAssert.notNull(dataItem, "数据项不存在");

        DataItemDetailResponse response = new DataItemDetailResponse();
        BeanUtil.copyProperties(dataItem, response);

        // 2. 获取数据项的所有字段值
        List<DataItemFieldValue> fieldValues = dataItemFieldValueService.getByDataItemId(id);

        // 3. 将字段值转换为包含完整字段信息的 DTO（委托给 DataSetFieldService 处理）
        List<DataItemFieldValueDto> fieldValueDtos = dataSetFieldService.convertToFieldValueDtos(
                dataItem.getDataSetId(),
                fieldValues
        );

        response.setFieldValues(fieldValueDtos);
        log.debug("获取数据项[{}]详情成功，共{}个字段值", id, fieldValueDtos.size());

        return response;
    }

    /**
     * 分页查询数据项
     * 支持多维度搜索：
     * - keyword: 专注于动态字段值搜索
     * - name: 数据项名称模糊匹配
     * - remark: 备注模糊匹配
     * - hasImage: 是否有图片过滤
     */
    @Override
    public Page<DataItem> pageDataItems(Page<DataItem> page, DataItemQueryRequest request) {
        LambdaQueryWrapper<DataItem> wrapper = buildDataItemQueryWrapper(request);
        return this.page(page, wrapper);
    }

    /**
     * 根据数据集ID获取所有数据项
     */
    @Override
    public List<DataItem> getByDataSetId(Long dataSetId) {
        return this.list(Wrappers.lambdaQuery(DataItem.class)
                .eq(DataItem::getDataSetId, dataSetId)
                .orderByDesc(DataItem::getCreateTime));
    }

    /**
     * 删除数据项
     * 同时删除关联的所有字段值
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDataItem(Long id) {
        DataItem dataItem = this.getById(id);
        ServiceAssert.notNull(dataItem, "数据项不存在");

        // 先删除字段值
        dataItemFieldValueService.deleteByDataItemId(id);

        this.removeByIdThrowEx(id);
        log.info("删除数据项成功: {}", dataItem.getName());
    }

    /**
     * 根据数据集ID统计数据项数量
     */
    @Override
    public Long countByDataSetId(Long dataSetId) {
        return this.count(Wrappers.lambdaQuery(DataItem.class)
                .eq(DataItem::getDataSetId, dataSetId));
    }

    /**
     * 构建数据项查询条件
     * 统一封装查询条件构建逻辑，供分页查询和导出功能复用
     *
     * @param request 查询请求参数
     * @return 构建好的查询条件包装器
     */
    private LambdaQueryWrapper<DataItem> buildDataItemQueryWrapper(DataItemQueryRequest request) {
        LambdaQueryWrapper<DataItem> wrapper = Wrappers.lambdaQuery(DataItem.class);

        if (Objects.nonNull(request)) {
            // 数据集ID过滤（可选）
            wrapper.eq(Objects.nonNull(request.getDataSetId()), DataItem::getDataSetId, request.getDataSetId());

            // 1. 关键词搜索：仅搜索动态字段值
            if (StrUtil.isNotBlank(request.getKeyword())) {
                String keyword = request.getKeyword();

                // 查询动态字段值中包含关键词的所有数据项ID
                List<Long> matchedDataItemIds = dataItemFieldValueService.list(
                                Wrappers.lambdaQuery(DataItemFieldValue.class)
                                        .select(DataItemFieldValue::getDataItemId)
                                        .like(DataItemFieldValue::getValue, keyword)
                        ).stream()
                        .map(DataItemFieldValue::getDataItemId)
                        .distinct()
                        .collect(Collectors.toList());

                // 如果有匹配结果，过滤出这些数据项
                if (CollUtil.isNotEmpty(matchedDataItemIds)) {
                    wrapper.in(DataItem::getId, matchedDataItemIds);
                    log.debug("动态字段值关键词[{}]搜索：匹配到{}个数据项", keyword, matchedDataItemIds.size());
                } else {
                    // 没有匹配结果，使用不存在的ID确保返回空集合
                    wrapper.eq(DataItem::getId, SystemConstants.MINUS_ONE_LONG);
                    log.debug("动态字段值关键词[{}]搜索：无匹配结果", keyword);
                }
            }

            // 2. 名称模糊搜索
            wrapper.like(StrUtil.isNotBlank(request.getName()), DataItem::getName, request.getName());

            // 3. 备注模糊搜索
            wrapper.like(StrUtil.isNotBlank(request.getRemark()), DataItem::getRemark, request.getRemark());

            // 4. 是否有图片过滤
            if (Objects.nonNull(request.getHasImage())) {
                if (request.getHasImage()) {
                    // 有图片：imagePath 不为 null
                    wrapper.isNotNull(DataItem::getImagePath);
                } else {
                    // 无图片：imagePath 为 null
                    wrapper.isNull(DataItem::getImagePath);
                }
            }
        }

        // 统一按创建时间倒序排序
        wrapper.orderByDesc(DataItem::getCreateTime);
        return wrapper;
    }

    /**
     * 为数据项保存字段值
     * 内部会先进行字段校验，再保存到数据库
     *
     * @param dataItemId  数据项ID
     * @param dataSetId   数据集ID
     * @param fieldValues 字段值映射
     */
    private void saveFieldValues(Long dataItemId, Long dataSetId, Map<Long, String> fieldValues) {
        // 先校验字段值的合法性
        validateFieldValues(dataSetId, fieldValues);

        // 校验通过后，保存字段值
        List<DataItemFieldValue> valueList = fieldValues.entrySet().stream()
                .map(entry -> {
                    DataItemFieldValue fieldValue = new DataItemFieldValue();
                    fieldValue.setDataItemId(dataItemId);
                    fieldValue.setFieldId(entry.getKey());
                    fieldValue.setValue(entry.getValue());
                    return fieldValue;
                }).collect(Collectors.toList());

        dataItemFieldValueService.saveBatch(valueList, true);
    }

    /**
     * 批量查询数据集的数据项数量
     *
     * @param dataSetIds 数据集ID列表
     * @return 数据集ID到数据项数量的映射
     */
    @Override
    public Map<Long, Long> countByDataSetIds(List<Long> dataSetIds) {
        if (CollUtil.isEmpty(dataSetIds)) {
            return new HashMap<>();
        }

        Map<Long, Long> result = new HashMap<>();

        // 查询所有相关的数据项
        List<DataItem> dataItems = this.list(
                Wrappers.lambdaQuery(DataItem.class)
                        .select(DataItem::getDataSetId)
                        .in(DataItem::getDataSetId, dataSetIds)
        );

        // 统计每个数据集的数据项数量
        Map<Long, Long> countMap = dataItems.stream()
                .collect(Collectors.groupingBy(DataItem::getDataSetId, Collectors.counting()));

        // 为所有数据集设置数量（没有数据项的设为0）
        for (Long dataSetId : dataSetIds) {
            result.put(dataSetId, countMap.getOrDefault(dataSetId, 0L));
        }

        return result;
    }

    /**
     * 校验字段值的合法性
     * 包括字段是否在数据集中配置、必填字段是否填写等
     *
     * @param dataSetId   数据集ID
     * @param fieldValues 字段值映射
     */
    private void validateFieldValues(Long dataSetId, Map<Long, String> fieldValues) {
        // 查询数据集配置的所有字段
        List<DataSetField> dataSetFields = dataSetFieldService.list(
                Wrappers.lambdaQuery(DataSetField.class)
                        .eq(DataSetField::getDataSetId, dataSetId));

        ServiceAssert.notEmpty(dataSetFields, "数据集未配置任何字段");

        // 构建字段ID到配置的映射
        Map<Long, DataSetField> fieldConfigMap = dataSetFields.stream()
                .collect(Collectors.toMap(DataSetField::getFieldId, item -> item));

        // 获取所有配置的字段ID集合
        Set<Long> configuredFieldIds = fieldConfigMap.keySet();

        // 获取所有必填字段ID集合
        Set<Long> requiredFieldIds = dataSetFields.stream()
                .filter(field -> Objects.nonNull(field.getRequired()) && field.getRequired())
                .map(DataSetField::getFieldId)
                .collect(Collectors.toSet());

        // 校验1: 检查提交的字段是否都在数据集配置中
        for (Long fieldId : fieldValues.keySet()) {
            ServiceAssert.state(configuredFieldIds.contains(fieldId),
                    String.format("字段ID[%d]未在数据集[%d]中配置", fieldId, dataSetId));
        }

        // 校验2: 检查必填字段是否都已填写
        for (Long requiredFieldId : requiredFieldIds) {
            ServiceAssert.state(fieldValues.containsKey(requiredFieldId),
                    String.format("字段ID[%d]为必填项，不能为空", requiredFieldId));

            String value = fieldValues.get(requiredFieldId);
            ServiceAssert.state(StrUtil.isNotBlank(value),
                    String.format("字段ID[%d]为必填项，值不能为空", requiredFieldId));
        }

        log.debug("数据集[{}]字段值校验通过，共{}个字段", dataSetId, fieldValues.size());
    }

    /**
     * 生成数据项导入模板
     */
    @Override
    public void generateImportTemplate(Long dataSetId, HttpServletResponse response) {
        try {
            // 1. 查询数据集信息（用于文件命名）
            DataSet dataSet = dataSetMapper.selectById(dataSetId);
            ServiceAssert.notNull(dataSet, "数据集不存在");

            // 2. 查询数据集关联的字段
            List<DataField> fields = dataSetFieldService.getByDataSetId(dataSetId);
            ServiceAssert.notEmpty(fields, "数据集未配置任何字段，无法生成导入模板");

            // 3. 生成表头
            List<List<String>> headList = ExcelUtils.generateImportTemplateHead(fields);

            // 4. 准备示例数据（可选）
            List<List<Object>> dataList = new ArrayList<>();
            List<Object> exampleRow = new ArrayList<>();
            exampleRow.add("示例数据");
            exampleRow.add("/images/example.jpg");
            exampleRow.add("这是示例备注");
            for (DataField field : fields) {
                // 根据字段类型提供不同的示例数据
                if (Objects.equals(field.getComponent(), ComponentType.DATETIME)) {
                    exampleRow.add("2024-01-01 12:00:00");
                } else if (Objects.equals(field.getComponent(), ComponentType.SELECT)) {
                    exampleRow.add("请从下拉列表选择");
                } else {
                    exampleRow.add("示例" + field.getName());
                }
            }
            dataList.add(exampleRow);

            // 5. 写入Excel，文件名包含数据集信息，并为SELECT类型字段添加下拉约束
            String filename = String.format("数据项导入模板_%s", dataSet.getName());
            ExcelUtils.writeExcel(response, filename, "数据项", headList, dataList, fields);

            log.info("生成数据集[{}]导入模板成功，文件名: {}，包含{}个字段", dataSet.getName(), filename, fields.size());
        } catch (IOException e) {
            log.error("生成导入模板失败", e);
            throw new RuntimeException("生成导入模板失败: " + e.getMessage());
        }
    }

    /**
     * 预览导入数据
     */
    @Override
    public DataItemImportPreviewResponse previewImport(Long dataSetId, MultipartFile file) {
        try {
            // 1. 查询数据集关联的字段
            List<DataField> fields = dataSetFieldService.getByDataSetId(dataSetId);
            ServiceAssert.notEmpty(fields, "数据集未配置任何字段，无法导入数据");

            // 2. 使用监听器解析Excel
            DataItemImportListener listener = new DataItemImportListener(fields);
            EasyExcel.read(file.getInputStream(), listener).sheet().doRead();

            // 3. 获取解析结果
            List<DataItemImportVO> resultList = listener.getResultList();
            ServiceAssert.notEmpty(resultList, "Excel文件中没有数据");

            // 4. 生成导入批次ID
            String importId = UUID.randomUUID().toString();

            // 5. 将解析结果缓存到Redis
            String cacheKey = CacheConstants.DATA_ITEM_IMPORT_PREFIX + importId;
            cacheManager.set(cacheKey, resultList, CacheConstants.DATA_ITEM_IMPORT_EXPIRE_MINUTES, TimeUnit.MINUTES);

            // 6. 构建字段表头信息
            List<DataItemImportPreviewResponse.FieldHeader> fieldHeaders = fields.stream()
                    .map(field -> DataItemImportPreviewResponse.FieldHeader.builder()
                            .fieldId(field.getId())
                            .fieldName(field.getName())
                            .fieldCode(field.getCode())
                            .required(field.getRequired())
                            .build())
                    .collect(Collectors.toList());

            // 7. 提取错误数据（方便前端单独展示）
            List<DataItemImportVO> errorData = resultList.stream()
                    .filter(vo -> !vo.getValid())
                    .collect(Collectors.toList());

            // 8. 构建响应
            DataItemImportPreviewResponse response = DataItemImportPreviewResponse.builder()
                    .importId(importId)
                    .dataSetId(dataSetId)
                    .totalRows(resultList.size())
                    .validRows(listener.getValidRows())
                    .errorRows(listener.getErrorRows())
                    .previewData(resultList)
                    .errorData(errorData)
                    .fieldHeaders(fieldHeaders)
                    .build();

            log.info("预览导入数据成功，批次ID: {}, 总行数: {}, 有效: {}, 错误: {}",
                    importId, resultList.size(), listener.getValidRows(), listener.getErrorRows());

            return response;
        } catch (IOException e) {
            log.error("解析Excel文件失败", e);
            throw new RuntimeException("解析Excel文件失败: " + e.getMessage());
        }
    }

    /**
     * 确认导入数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DataItemImportResultResponse confirmImport(DataItemImportConfirmRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            // 1. 从缓存中获取预览数据
            String cacheKey = CacheConstants.DATA_ITEM_IMPORT_PREFIX + request.getImportId();
            List<DataItemImportVO> cachedData = cacheManager.getList(cacheKey, DataItemImportVO.class);
            ServiceAssert.notNull(cachedData, "导入数据已过期，请重新上传");

            // 2. 查询数据集字段（用于构建字段编码到字段ID的映射）
            List<DataField> fields = dataSetFieldService.getByDataSetId(request.getDataSetId());
            Map<String, Long> fieldCodeToIdMap = fields.stream()
                    .collect(Collectors.toMap(DataField::getCode, DataField::getId));

            // 3. 批量导入有效数据
            int successCount = 0;
            int failedCount = 0;
            List<String> errorMessages = new ArrayList<>();

            for (DataItemImportVO importVO : request.getDataItems()) {
                if (!importVO.getValid()) {
                    failedCount++;
                    continue;
                }

                try {
                    // 3.1 创建数据项
                    DataItem dataItem = new DataItem();
                    dataItem.setDataSetId(request.getDataSetId());
                    dataItem.setName(importVO.getName());
                    dataItem.setImagePath(importVO.getImagePath());
                    dataItem.setRemark(importVO.getRemark());

                    this.save(dataItem, true);

                    // 3.2 保存字段值（将字段编码转换为字段ID）
                    if (CollUtil.isNotEmpty(importVO.getFieldValues())) {
                        Map<Long, String> fieldValues = new HashMap<>();
                        for (Map.Entry<String, String> entry : importVO.getFieldValues().entrySet()) {
                            Long fieldId = fieldCodeToIdMap.get(entry.getKey());
                            if (fieldId != null) {
                                fieldValues.put(fieldId, entry.getValue());
                            }
                        }
                        saveFieldValues(dataItem.getId(), request.getDataSetId(), fieldValues);
                    }

                    successCount++;
                } catch (Exception e) {
                    failedCount++;
                    errorMessages.add(String.format("第%d行导入失败: %s", importVO.getRowNum(), e.getMessage()));
                    log.error("导入第{}行数据失败", importVO.getRowNum(), e);
                }
            }

            // 4. 清除缓存
            cacheManager.delete(cacheKey);

            // 5. 构建响应
            long duration = System.currentTimeMillis() - startTime;
            DataItemImportResultResponse response = DataItemImportResultResponse.builder()
                    .importId(request.getImportId())
                    .totalRows(request.getDataItems().size())
                    .successRows(successCount)
                    .failedRows(failedCount)
                    .duration(duration)
                    .errorMessage(errorMessages.isEmpty() ? null : String.join("; ", errorMessages))
                    .build();

            log.info("导入数据完成，批次ID: {}, 成功: {}, 失败: {}, 耗时: {}ms",
                    request.getImportId(), successCount, failedCount, duration);

            return response;
        } catch (Exception e) {
            log.error("确认导入数据失败", e);
            throw new RuntimeException("导入失败: " + e.getMessage());
        }
    }

    /**
     * 导出数据项
     */
    @Override
    public void exportDataItems(Page<DataItem> page, DataItemQueryRequest request, HttpServletResponse response) {
        try {
            // 导出功能必须指定数据集ID，因为需要获取字段定义
            ServiceAssert.notNull(request.getDataSetId(), "导出数据时数据集ID不能为空");

            // 1. 查询数据集信息（用于文件命名）
            DataSet dataSet = dataSetMapper.selectById(request.getDataSetId());
            ServiceAssert.notNull(dataSet, "数据集不存在");

            // 2. 查询数据集字段
            List<DataField> fields = dataSetFieldService.getByDataSetId(request.getDataSetId());
            ServiceAssert.notEmpty(fields, "数据集未配置任何字段");

            // 3. 构建字段ID到字段编码的映射
            Map<Long, String> fieldIdToCodeMap = fields.stream()
                    .collect(Collectors.toMap(DataField::getId, DataField::getCode));

            // 4. 查询数据项
            List<DataItem> dataItems;
            LambdaQueryWrapper<DataItem> wrapper = buildDataItemQueryWrapper(request);

            // 根据 request.exportAll 参数决定导出范围（默认为false，导出当前页）
            Boolean exportAll = request.getExportAll();
            if (Boolean.TRUE.equals(exportAll)) {
                // 导出符合条件的全部数据（忽略分页参数）
                dataItems = this.list(wrapper);
                log.info("导出全部数据，共{}条", dataItems.size());
            } else {
                // 仅导出当前页数据（使用前端传入的分页参数）
                Page<DataItem> pageResult = this.page(page, wrapper);
                dataItems = pageResult.getRecords();
                log.info("导出当前页数据，第{}页，每页{}条，实际{}条",
                        page.getCurrent(), page.getSize(), dataItems.size());
            }
            
            ServiceAssert.notEmpty(dataItems, "没有可导出的数据");

            // 5. 查询所有数据项的字段值
            List<Long> dataItemIds = dataItems.stream().map(DataItem::getId).collect(Collectors.toList());
            List<DataItemFieldValue> allFieldValues = dataItemFieldValueService.list(
                    Wrappers.lambdaQuery(DataItemFieldValue.class)
                            .in(DataItemFieldValue::getDataItemId, dataItemIds)
            );

            // 按数据项ID分组
            Map<Long, Map<String, String>> dataItemFieldValuesMap = new HashMap<>();
            for (DataItemFieldValue fieldValue : allFieldValues) {
                dataItemFieldValuesMap.computeIfAbsent(fieldValue.getDataItemId(), k -> new HashMap<>());
                String fieldCode = fieldIdToCodeMap.get(fieldValue.getFieldId());
                if (fieldCode != null) {
                    dataItemFieldValuesMap.get(fieldValue.getDataItemId()).put(fieldCode, fieldValue.getValue());
                }
            }

            // 6. 构建Excel数据
            List<List<String>> headList = ExcelUtils.generateExportHead(fields);
            List<List<Object>> dataList = new ArrayList<>();

            for (DataItem dataItem : dataItems) {
                List<Object> row = new ArrayList<>();
                row.add(dataItem.getId());
                row.add(dataItem.getName());
                row.add(dataItem.getImagePath());
                row.add(dataItem.getRemark());

                // 添加动态字段值
                Map<String, String> fieldValues = dataItemFieldValuesMap.getOrDefault(dataItem.getId(), new HashMap<>());
                for (DataField field : fields) {
                    row.add(fieldValues.getOrDefault(field.getCode(), ""));
                }

                dataList.add(row);
            }

            // 7. 写入Excel，文件名包含数据集信息
            String filename = String.format("数据项导出_%s", dataSet.getName());
            ExcelUtils.writeExcel(response, filename, "数据项", headList, dataList);

            log.info("导出数据集[{}]数据项成功，共{}条，文件名: {}", dataSet.getName(), dataItems.size(), filename);
        } catch (IOException e) {
            log.error("导出数据失败", e);
            throw new RuntimeException("导出数据失败: " + e.getMessage());
        }
    }
}
