package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.DataItemMapper;
import net.qrxa.model.dto.DataItemFieldValueDto;
import net.qrxa.model.entity.DataItem;
import net.qrxa.model.entity.DataItemFieldValue;
import net.qrxa.model.entity.DataSetField;
import net.qrxa.model.request.DataItemCreateRequest;
import net.qrxa.model.request.DataItemQueryRequest;
import net.qrxa.model.request.DataItemUpdateRequest;
import net.qrxa.model.response.DataItemDetailResponse;
import net.qrxa.service.DataItemFieldValueService;
import net.qrxa.service.DataItemService;
import net.qrxa.service.DataSetFieldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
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
     * 支持按数据集ID、关键词、名称和是否有图片查询
     */
    @Override
    public Page<DataItem> pageDataItems(Page<DataItem> page, DataItemQueryRequest request) {
        LambdaQueryWrapper<DataItem> wrapper = Wrappers.lambdaQuery(DataItem.class);

        if (Objects.nonNull(request)) {
            wrapper.eq(DataItem::getDataSetId, request.getDataSetId())
                    .like(StrUtil.isNotBlank(request.getKeyword()), DataItem::getName, request.getKeyword())
                    .like(StrUtil.isNotBlank(request.getName()), DataItem::getName, request.getName());

            if (Objects.nonNull(request.getHasImage())) {
                if (request.getHasImage()) {
                    wrapper.isNotNull(DataItem::getImagePath)
                            .ne(DataItem::getImagePath, "");
                } else {
                    wrapper.and(w -> w.isNull(DataItem::getImagePath).or().eq(DataItem::getImagePath, ""));
                }
            }
        }

        wrapper.orderByDesc(DataItem::getCreateTime);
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
}
