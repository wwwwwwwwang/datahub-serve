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
import net.qrxa.mapper.DataFieldMapper;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.entity.DataSetField;
import net.qrxa.model.request.DataFieldCreateRequest;
import net.qrxa.model.request.DataFieldQueryRequest;
import net.qrxa.model.request.DataFieldUpdateRequest;
import net.qrxa.service.DataFieldService;
import net.qrxa.service.DataSetFieldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据字段服务实现类
 * 提供数据字段管理相关的业务逻辑实现
 *
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataFieldServiceImpl extends BaseServiceImpl<DataFieldMapper, DataField> implements DataFieldService {

    private final DataSetFieldService dataSetFieldService;

    /**
     * 创建数据字段
     * 检查编码唯一性并创建新的数据字段
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDataField(DataFieldCreateRequest request) {
        // 检查编码是否已存在
        DataField existingField = this.getByCode(request.getCode());
        ServiceAssert.isNull(existingField, "字段编码已存在");

        DataField dataField = new DataField();
        BeanUtil.copyProperties(request, dataField);

        this.save(dataField, true);
        log.info("创建数据字段成功: {}", dataField.getName());
    }

    /**
     * 更新数据字段
     * 检查字段存在性和编码唯一性后更新
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDataField(DataFieldUpdateRequest request) {
        // 检查字段是否存在
        DataField existingField = this.getById(request.getId());
        ServiceAssert.notNull(existingField, "数据字段不存在");

        // 检查编码唯一性（排除当前记录）
        if (StrUtil.isNotBlank(request.getCode()) && !Objects.equals(request.getCode(), existingField.getCode())) {
            DataField codeCheck = this.getByCode(request.getCode());
            ServiceAssert.isNull(codeCheck, "字段编码已存在");
        }

        // 将request转换为entity进行更新
        DataField field = BeanUtil.copyProperties(request, DataField.class);
        this.updateById(field, true);
        log.info("更新数据字段成功: {}", field.getName());
    }

    /**
     * 根据ID获取数据字段详情
     */
    @Override
    public DataField getDataFieldById(Long id) {
        DataField dataField = this.getById(id);
        ServiceAssert.notNull(dataField, "数据字段不存在");
        return dataField;
    }

    /**
     * 根据编码获取数据字段
     */
    @Override
    public DataField getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }

        return this.getOneByColumn(DataField::getCode, code);
    }

    /**
     * 分页查询数据字段列表
     * 支持按名称、编码、组件类型、类型ID和是否必填查询
     */
    @Override
    public Page<DataField> pageDataFields(Page<DataField> page, DataFieldQueryRequest request) {
        LambdaQueryWrapper<DataField> wrapper = Wrappers.lambdaQuery(DataField.class);

        if (Objects.nonNull(request)) {
            wrapper.like(StrUtil.isNotBlank(request.getName()), DataField::getName, request.getName())
                    .like(StrUtil.isNotBlank(request.getCode()), DataField::getCode, request.getCode())
                    .eq(StrUtil.isNotBlank(request.getComponent()), DataField::getComponent, request.getComponent())
                    .eq(Objects.nonNull(request.getRequired()), DataField::getRequired, request.getRequired());
        }

        wrapper.orderByAsc(DataField::getSort).orderByDesc(DataField::getCreateTime);

        // 创建Entity分页对象进行数据库查询
        this.page(page, wrapper);

        // 转换为DTO
        return page;
    }

    /**
     * 获取所有数据字段
     * 按排序和创建时间排列
     */
    @Override
    public List<DataField> getAllDataFields() {
        LambdaQueryWrapper<DataField> wrapper = Wrappers.lambdaQuery(DataField.class);
        wrapper.orderByAsc(DataField::getSort).orderByDesc(DataField::getCreateTime);
        return this.list(wrapper);
    }

    /**
     * 删除数据字段
     * 检查字段存在性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDataField(Long id) {
        DataField dataField = this.getById(id);
        ServiceAssert.notNull(dataField, "数据字段不存在");

        this.removeByIdThrowEx(id);
        log.info("删除数据字段成功: {}", dataField.getName());
    }

    /**
     * 根据数据集ID获取字段列表（融合字段配置）
     * 通过DataSetField关联查询，优先使用字段配置，如果字段配置没有配置则使用字段默认配置
     *
     * @param dataSetId 数据集ID，用于查询关联的字段信息
     * @return List<DataField> 包含字段详细信息的列表，按字段配置排序顺序返回
     */
    @Override
    public List<DataField> getByDataSetId(Long dataSetId) {
        // 先查询数据集字段获取字段ID列表
        List<DataSetField> templates = dataSetFieldService.list(
                Wrappers.lambdaQuery(DataSetField.class)
                        .eq(DataSetField::getDataSetId, dataSetId)
                        .orderByAsc(DataSetField::getSort)
        );

        if (CollUtil.isEmpty(templates)) {
            return new ArrayList<>();
        }

        // 提取字段ID列表
        List<Long> fieldIds = templates.stream()
                .map(DataSetField::getFieldId)
                .collect(Collectors.toList());

        // 查询字段信息
        List<DataField> fields = this.listByIds(fieldIds);
        Map<Long, DataField> fieldMap = fields.stream()
                .collect(Collectors.toMap(DataField::getId, field -> field));

        // 直接构建字段列表（按字段配置排序），优先使用字段配置覆盖字段默认值
        return templates.stream()
                .filter(template -> fieldMap.containsKey(template.getFieldId()))
                .map(template -> {
                    DataField field = fieldMap.get(template.getFieldId());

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
        List<DataSetField> allTemplates = dataSetFieldService.list(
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
        List<DataField> allFields = this.listByIds(fieldIds);
        Map<Long, DataField> fieldMap = allFields.stream()
                .collect(Collectors.toMap(DataField::getId, field -> field));

        // 直接构建字段列表并按数据集ID分组，优先使用字段配置覆盖字段默认值
        Map<Long, List<DataField>> result = allTemplates.stream()
                .filter(template -> fieldMap.containsKey(template.getFieldId()))
                .collect(Collectors.groupingBy(
                        DataSetField::getDataSetId,
                        Collectors.mapping(template -> {
                            DataField field = fieldMap.get(template.getFieldId());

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
}
