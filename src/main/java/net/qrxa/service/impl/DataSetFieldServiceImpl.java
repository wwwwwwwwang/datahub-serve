package net.qrxa.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.DataSetFieldMapper;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.entity.DataSetField;
import net.qrxa.model.request.DataSetFieldAddRequest;
import net.qrxa.model.request.DataSetFieldRemoveRequest;
import net.qrxa.service.DataFieldService;
import net.qrxa.service.DataSetFieldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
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

    private final DataFieldService dataFieldService;

    /**
     * 获取数据集的字段列表
     * 返回数据集已关联的字段详细信息
     */
    @Override
    public List<DataField> getFieldsByDataSetId(Long dataSetId) {
        ServiceAssert.notNull(dataSetId, "数据集ID不能为空");

        // 查询数据集字段关联
        LambdaQueryWrapper<DataSetField> wrapper = Wrappers.lambdaQuery(DataSetField.class)
                .eq(DataSetField::getDataSetId, dataSetId)
                .orderByAsc(DataSetField::getSort);
        List<DataSetField> dataSetFields = this.list(wrapper);

        if (CollUtil.isEmpty(dataSetFields)) {
            return new ArrayList<>();
        }

        // 提取字段ID列表
        List<Long> fieldIds = dataSetFields.stream()
                .map(DataSetField::getFieldId)
                .collect(Collectors.toList());

        // 查询字段详情
        List<DataField> fields = dataFieldService.listByIds(fieldIds);

        log.info("获取数据集[{}]的字段列表成功，共{}个字段", dataSetId, fields.size());
        return fields;
    }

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
}
