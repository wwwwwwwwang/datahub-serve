package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.DataFieldMapper;
import net.qrxa.mapper.DataSetFieldMapper;
import net.qrxa.model.dto.DataItemFieldValueDto;
import net.qrxa.model.dto.FieldOption;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.entity.DataItemFieldValue;
import net.qrxa.model.entity.DataSetField;
import net.qrxa.model.enums.ComponentType;
import net.qrxa.model.request.DataSetFieldAddRequest;
import net.qrxa.model.request.DataSetFieldRemoveRequest;
import net.qrxa.model.request.DataSetFieldUpdateRequest;
import net.qrxa.service.DataSetFieldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据集字段服务实现类
 * 提供数据集字段管理相关的业务逻辑实现
 * 管理数据集与字段的关联关系
 *
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataSetFieldServiceImpl extends BaseServiceImpl<DataSetFieldMapper, DataSetField> implements DataSetFieldService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    
    private final DataFieldMapper dataFieldMapper;

    /**
     * 添加字段到数据集
     * 只创建基本的关联关系，其他配置字段后续单独设置
     * 支持单个或批量添加
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFields(DataSetFieldAddRequest request) {
        ServiceAssert.notNull(request, "添加请求不能为空");
        ServiceAssert.notNull(request.getDataSetId(), "数据集ID不能为空");
        ServiceAssert.notEmpty(request.getFieldIds(), "字段ID列表不能为空");

        // 查询已存在的关联
        LambdaQueryWrapper<DataSetField> wrapper = Wrappers.lambdaQuery(DataSetField.class)
                .eq(DataSetField::getDataSetId, request.getDataSetId())
                .in(DataSetField::getFieldId, request.getFieldIds());
        List<DataSetField> existingFields = this.list(wrapper);
        List<Long> existingFieldIds = existingFields.stream()
                .map(DataSetField::getFieldId)
                .collect(Collectors.toList());

        // 过滤掉已存在的字段
        List<Long> newFieldIds = request.getFieldIds().stream()
                .filter(fieldId -> !existingFieldIds.contains(fieldId))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(newFieldIds)) {
            log.warn("数据集[{}]要添加的字段都已存在", request.getDataSetId());
            return;
        }

        // 构建新的关联关系（只设置基本的 dataSetId 和 fieldId）
        List<DataSetField> newDataSetFields = new ArrayList<>(newFieldIds.size());
        for (Long fieldId : newFieldIds) {
            DataSetField dataSetField = new DataSetField();
            dataSetField.setDataSetId(request.getDataSetId());
            dataSetField.setFieldId(fieldId);
            newDataSetFields.add(dataSetField);
        }

        // 批量保存
        boolean result = this.saveBatch(newDataSetFields);
        ServiceAssert.state(result, "添加字段到数据集失败");

        log.info("添加字段到数据集[{}]成功，共{}个字段", request.getDataSetId(), newFieldIds.size());
    }

    /**
     * 从数据集移除字段
     * 支持单个或批量移除
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFields(DataSetFieldRemoveRequest request) {
        ServiceAssert.notNull(request, "移除请求不能为空");
        ServiceAssert.notNull(request.getDataSetId(), "数据集ID不能为空");
        ServiceAssert.notEmpty(request.getFieldIds(), "字段ID列表不能为空");

        // 先查询是否存在关联关系
        LambdaQueryWrapper<DataSetField> wrapper = Wrappers.lambdaQuery(DataSetField.class)
                .eq(DataSetField::getDataSetId, request.getDataSetId())
                .in(DataSetField::getFieldId, request.getFieldIds());
        List<DataSetField> existingFields = this.list(wrapper);

        if (CollUtil.isEmpty(existingFields)) {
            log.warn("数据集[{}]与指定字段不存在关联关系，无需删除", request.getDataSetId());
            return;
        }

        // 删除关联关系
        List<Long> existingIds = existingFields.stream()
                .map(DataSetField::getId)
                .collect(Collectors.toList());
        boolean result = this.removeByIds(existingIds);
        ServiceAssert.state(result, "移除字段失败");

        log.info("从数据集[{}]移除字段成功，实际删除{}个关联", request.getDataSetId(), existingFields.size());
    }

    /**
     * 更新数据集字段配置
     * 更新指定字段在数据集中的配置信息（是否必填、排序、默认值、备注）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFieldConfig(DataSetFieldUpdateRequest request) {
        ServiceAssert.notNull(request, "更新请求不能为空");
        ServiceAssert.notNull(request.getDataSetId(), "数据集ID不能为空");
        ServiceAssert.notNull(request.getFieldId(), "字段ID不能为空");

        // 查询数据集字段关联关系
        LambdaQueryWrapper<DataSetField> wrapper = Wrappers.lambdaQuery(DataSetField.class)
                .eq(DataSetField::getDataSetId, request.getDataSetId())
                .eq(DataSetField::getFieldId, request.getFieldId());
        DataSetField dataSetField = this.getOne(wrapper);
        ServiceAssert.notNull(dataSetField, "数据集与字段的关联关系不存在");

        // 如果要更新 defaultValue，需要校验其是否符合字段规则
        if (Objects.nonNull(request.getDefaultValue()) && StrUtil.isNotBlank(request.getDefaultValue())) {
        }

        // 更新字段配置（只更新非空字段）
        boolean needUpdate = false;
        if (Objects.nonNull(request.getRequired())) {
            dataSetField.setRequired(request.getRequired());
            needUpdate = true;
        }
        if (Objects.nonNull(request.getSort())) {
            dataSetField.setSort(request.getSort());
            needUpdate = true;
        }
        if (StrUtil.isNotBlank(request.getDefaultValue())) {
            // 校验默认值是否符合字段规则
            validateDefaultValue(request.getFieldId(), request.getDefaultValue());
            dataSetField.setDefaultValue(request.getDefaultValue());
            needUpdate = true;
        }
        if (Objects.nonNull(request.getRemark())) {
            dataSetField.setRemark(request.getRemark());
            needUpdate = true;
        }

        if (!needUpdate) {
            log.warn("数据集[{}]字段[{}]无需更新任何配置", request.getDataSetId(), request.getFieldId());
            return;
        }

        // 执行更新
        this.updateById(dataSetField, true);

        log.info("更新数据集[{}]字段[{}]配置成功", request.getDataSetId(), request.getFieldId());
    }

    /**
     * 校验默认值是否符合字段规则
     * 对于 SELECT 组件，默认值必须是 options 中的某个值
     *
     * @param fieldId      字段ID
     * @param defaultValue 默认值
     */
    private void validateDefaultValue(Long fieldId, String defaultValue) {
        // 查询字段信息
        DataField field = dataFieldMapper.selectById(fieldId);
        ServiceAssert.notNull(field, "字段不存在");

        // 如果不是 SELECT 组件，无需校验
        if (!ComponentType.SELECT.equals(field.getComponent())) {
            return;
        }

        // SELECT 组件必须有 options
        ServiceAssert.isTrue(StrUtil.isNotBlank(field.getOptions()), "下拉选择框组件的可选项不能为空");

        // 解析 options
        List<FieldOption> optionList;
        try {
            optionList = OBJECT_MAPPER.readValue(field.getOptions(), new TypeReference<List<FieldOption>>() {
            });
        } catch (Exception e) {
            log.error("解析字段可选项失败: fieldId={}", fieldId, e);
            throw new IllegalArgumentException("字段可选项格式不正确");
        }

        ServiceAssert.isTrue(CollUtil.isNotEmpty(optionList), "下拉选择框组件至少需要一个可选项");

        // 校验 defaultValue 是否在 options 中
        boolean found = optionList.stream()
                .anyMatch(option -> defaultValue.equals(option.getValue()));
        ServiceAssert.isTrue(found, "默认值必须是可选项中的某个值");
    }

    /**
     * 根据数据集ID获取字段列表（融合字段配置）
     * 通过 DataSetField 关联查询，优先使用数据集字段配置覆盖全局字段配置
     *
     * <p>配置覆盖规则：
     * <ul>
     *   <li>required: 优先使用 DataSetField.required，未配置则使用 DataField.required</li>
     *   <li>sort: 优先使用 DataSetField.sort，未配置则使用 DataField.sort</li>
     *   <li>defaultValue: 优先使用 DataSetField.defaultValue，未配置则使用 DataField.defaultValue</li>
     * </ul>
     *
     * @param dataSetId 数据集ID
     * @return 包含字段详细信息的列表，按数据集字段配置的排序顺序返回
     */
    @Override
    public List<DataField> getByDataSetId(Long dataSetId) {
        ServiceAssert.notNull(dataSetId, "数据集ID不能为空");
        
        // 先查询数据集字段获取字段ID列表
        List<DataSetField> templates = this.list(
                Wrappers.lambdaQuery(DataSetField.class)
                        .eq(DataSetField::getDataSetId, dataSetId)
                        .orderByAsc(DataSetField::getSort)
        );

        if (CollUtil.isEmpty(templates)) {
            log.info("数据集[{}]未配置任何字段", dataSetId);
            return new ArrayList<>();
        }

        // 提取字段ID列表
        List<Long> fieldIds = templates.stream()
                .map(DataSetField::getFieldId)
                .collect(Collectors.toList());

        // 查询字段信息
        List<DataField> fields = dataFieldMapper.selectBatchIds(fieldIds);
        Map<Long, DataField> fieldMap = fields.stream()
                .collect(Collectors.toMap(DataField::getId, field -> field));

        // 直接构建字段列表（按字段配置排序），优先使用字段配置覆盖字段默认值
        List<DataField> result = templates.stream()
                .filter(template -> fieldMap.containsKey(template.getFieldId()))
                .map(template -> {
                    DataField originalField = fieldMap.get(template.getFieldId());
                    // 创建新对象，避免修改原始数据
                    DataField field = BeanUtil.copyProperties(originalField, DataField.class);

                    // 优先使用字段配置覆盖字段默认配置
                    if (Objects.nonNull(template.getRequired())) {
                        field.setRequired(template.getRequired());
                    }
                    if (Objects.nonNull(template.getSort())) {
                        field.setSort(template.getSort());
                    }
                    if (Objects.nonNull(template.getDefaultValue())) {
                        field.setDefaultValue(template.getDefaultValue());
                    }

                    return field;
                })
                .collect(Collectors.toList());

        log.info("获取数据集[{}]的字段列表成功，共{}个字段", dataSetId, result.size());
        return result;
    }

    /**
     * 批量根据数据集ID获取字段列表（融合字段配置）
     * 通过DataSetField关联查询
     *
     * @param dataSetIds 数据集ID列表
     * @return 数据集ID到融合了字段配置的字段列表的映射
     */
    @Override
    public Map<Long, List<DataField>> getByDataSetIds(List<Long> dataSetIds) {
        if (CollUtil.isEmpty(dataSetIds)) {
            return new HashMap<>();
        }

        // 先查询所有相关的数据集字段
        List<DataSetField> allTemplates = this.list(
                Wrappers.lambdaQuery(DataSetField.class)
                        .in(DataSetField::getDataSetId, dataSetIds)
                        .orderByAsc(DataSetField::getDataSetId)
                        .orderByAsc(DataSetField::getSort)
        );

        if (CollUtil.isEmpty(allTemplates)) {
            // 为所有数据集设置空列表
            Map<Long, List<DataField>> emptyResult = new HashMap<>();
            for (Long dataSetId : dataSetIds) {
                emptyResult.put(dataSetId, new ArrayList<>());
            }
            return emptyResult;
        }

        // 提取所有字段ID
        List<Long> fieldIds = allTemplates.stream()
                .map(DataSetField::getFieldId)
                .distinct()
                .collect(Collectors.toList());

        // 查询所有字段信息
        List<DataField> allFields = dataFieldMapper.selectBatchIds(fieldIds);
        Map<Long, DataField> fieldMap = allFields.stream()
                .collect(Collectors.toMap(DataField::getId, field -> field));

        // 直接构建字段列表并按数据集ID分组，优先使用字段配置覆盖字段默认值
        Map<Long, List<DataField>> result = allTemplates.stream()
                .filter(template -> fieldMap.containsKey(template.getFieldId()))
                .collect(Collectors.groupingBy(
                        DataSetField::getDataSetId,
                        Collectors.mapping(template -> {
                            DataField originalField = fieldMap.get(template.getFieldId());
                            // 创建新对象，避免修改原始数据（多个数据集可能引用同一个字段）
                            DataField field = BeanUtil.copyProperties(originalField, DataField.class);

                            // 优先使用字段配置覆盖字段默认配置
                            if (Objects.nonNull(template.getRequired())) {
                                field.setRequired(template.getRequired());
                            }
                            if (Objects.nonNull(template.getSort())) {
                                field.setSort(template.getSort());
                            }
                            if (Objects.nonNull(template.getDefaultValue())) {
                                field.setDefaultValue(template.getDefaultValue());
                            }

                            return field;
                        }, Collectors.toList())
                ));

        // 为没有字段的数据集设置空列表
        for (Long dataSetId : dataSetIds) {
            result.putIfAbsent(dataSetId, new ArrayList<>());
        }

        return result;
    }

    /**
     * 批量统计数据集的字段数量
     */
    @Override
    public Map<Long, Long> countByDataSetIds(List<Long> dataSetIds) {
        if (CollUtil.isEmpty(dataSetIds)) {
            return new HashMap<>();
        }

        // 查询所有相关的数据集字段，按数据集ID分组统计
        List<DataSetField> allFields = this.list(
                Wrappers.lambdaQuery(DataSetField.class)
                        .in(DataSetField::getDataSetId, dataSetIds)
        );

        // 按数据集ID分组统计数量
        Map<Long, Long> countMap = allFields.stream()
                .collect(Collectors.groupingBy(
                        DataSetField::getDataSetId,
                        Collectors.counting()
                ));

        // 为没有字段的数据集设置数量为0
        for (Long dataSetId : dataSetIds) {
            countMap.putIfAbsent(dataSetId, 0L);
        }

        return countMap;
    }

    /**
     * 将字段值列表转换为包含完整字段信息的 DTO 列表
     * 该方法封装了字段值到 DTO 的转换逻辑，遵循单一职责原则
     *
     * 重要：返回数据集配置的所有字段，包括没有填写值的字段（value 为 null）
     * 这样前端可以：
     * 1. 显示完整的表单结构
     * 2. 知道哪些字段未填写
     * 3. 正确进行表单验证
     *
     * @param dataSetId   数据集ID
     * @param fieldValues 字段值列表（可能为空或部分字段有值）
     * @return 包含完整字段信息的 DTO 列表（包括无值字段）
     */
    @Override
    public List<DataItemFieldValueDto> convertToFieldValueDtos(Long dataSetId, List<DataItemFieldValue> fieldValues) {
        // 1. 获取数据集的所有字段配置
        List<DataField> dataSetFields = this.getByDataSetId(dataSetId);
        if (CollUtil.isEmpty(dataSetFields)) {
            log.warn("数据集[{}]未配置任何字段", dataSetId);
            return new ArrayList<>();
        }

        // 2. 构建字段ID到字段值的映射，便于快速查找
        Map<Long, String> valueMap = new HashMap<>();
        if (CollUtil.isNotEmpty(fieldValues)) {
            valueMap = fieldValues.stream()
                    .collect(Collectors.toMap(
                            DataItemFieldValue::getFieldId,
                            DataItemFieldValue::getValue,
                            (v1, v2) -> v1 // 如果有重复，保留第一个
                    ));
        }

        // 3. 遍历所有字段配置，构建完整的 DTO 列表
        // 关键：遍历的是 dataSetFields（所有字段），而不是 fieldValues（有值的字段）
        Map<Long, String> finalValueMap = valueMap;
        List<DataItemFieldValueDto> result = dataSetFields.stream()
                .map(field -> {
                    // 使用 BeanUtil 自动复制所有匹配的字段
                    DataItemFieldValueDto dto = BeanUtil.copyProperties(field, DataItemFieldValueDto.class);
                    // 设置字段值（如果该字段有值则填充，没有值则为 null）
                    dto.setValue(finalValueMap.get(field.getId()));
                    return dto;
                })
                .sorted(Comparator.comparing(DataItemFieldValueDto::getSort)) // 按排序字段排序
                .collect(Collectors.toList());

        log.debug("数据集[{}]字段值转换成功，配置{}个字段，填写{}个字段",
                dataSetId, dataSetFields.size(), valueMap.size());
        return result;
    }
}
