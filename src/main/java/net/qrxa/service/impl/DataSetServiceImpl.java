package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.utils.PageUtils;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.DataSetMapper;
import net.qrxa.model.dto.DataSetDTO;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.entity.DataSet;
import net.qrxa.model.request.DataSetCreateRequest;
import net.qrxa.model.request.DataSetQueryRequest;
import net.qrxa.model.request.DataSetUpdateRequest;
import net.qrxa.service.DataItemService;
import net.qrxa.service.DataSetFieldService;
import net.qrxa.service.DataSetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 数据集服务实现类
 * 提供数据集管理相关的业务逻辑实现
 *
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataSetServiceImpl extends BaseServiceImpl<DataSetMapper, DataSet> implements DataSetService {

    private final DataItemService dataItemService;
    private final DataSetFieldService dataSetFieldService;

    /**
     * 创建数据集
     * 检查编码唯一性并创建新的数据集
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createDataSet(DataSetCreateRequest request) {
        // 检查编码是否已存在
        DataSet existingDataSet = this.getByCode(request.getCode());
        ServiceAssert.isNull(existingDataSet, "数据集编码已存在");

        DataSet dataSet = new DataSet();
        BeanUtil.copyProperties(request, dataSet);

        this.save(dataSet, true);
        log.info("创建数据集成功: {}", dataSet.getName());
    }

    /**
     * 更新数据集
     * 检查数据集存在性和编码唯一性后更新
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDataSet(DataSetUpdateRequest request) {
        // 检查数据集是否存在
        DataSet existingDataSet = this.getById(request.getId());
        ServiceAssert.notNull(existingDataSet, "数据集不存在");

        // 检查编码唯一性（排除当前记录）
        if (StrUtil.isNotBlank(request.getCode()) && !Objects.equals(request.getCode(), existingDataSet.getCode())) {
            DataSet codeCheck = this.getByCode(request.getCode());
            ServiceAssert.isNull(codeCheck, "数据集编码已存在");
        }

        BeanUtil.copyProperties(request, existingDataSet, "id", "createBy", "createTime");
        this.updateById(existingDataSet, true);
        log.info("更新数据集成功: {}", existingDataSet.getName());
    }

    /**
     * 根据ID获取数据集详情
     * 包含完整的字段信息和数据项数量
     */
    @Override
    public DataSetDTO getDataSetById(Long id) {
        DataSet dataSet = this.getById(id);
        ServiceAssert.notNull(dataSet, "数据集不存在");

        DataSetDTO dto = new DataSetDTO();
        BeanUtil.copyProperties(dataSet, dto);

        // 获取数据项数量
        Long itemCount = dataItemService.countByDataSetId(id);
        dto.setItemCount(itemCount);

        // 获取字段列表（融合字段配置）
        List<DataField> fields = dataSetFieldService.getByDataSetId(id);
        dto.setFields(fields);

        return dto;
    }

    /**
     * 根据编码获取数据集
     */
    @Override
    public DataSet getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }

        return this.getOneByColumn(DataSet::getCode, code);
    }

    /**
     * 分页查询数据集列表
     * 支持按名称和编码模糊查询
     */
    @Override
    public Page<DataSetDTO> pageDataSets(Page<DataSet> page, DataSetQueryRequest request) {
        LambdaQueryWrapper<DataSet> wrapper = Wrappers.lambdaQuery(DataSet.class);

        wrapper.like(StrUtil.isNotBlank(request.getName()), DataSet::getName, request.getName())
                .like(StrUtil.isNotBlank(request.getCode()), DataSet::getCode, request.getCode())
                .eq(Objects.nonNull(request.getStatus()), DataSet::getStatus, request.getStatus());

        wrapper.orderByDesc(DataSet::getCreateTime);

        this.page(page, wrapper);

        // 转换为DTO
        Page<DataSetDTO> dtoPage = PageUtils.convert(page, DataSetDTO.class);

        // 批量查询数据项数量和字段数量，避免N+1查询问题
        List<Long> dataSetIds = dtoPage.getRecords().stream()
                .map(DataSetDTO::getId)
                .collect(Collectors.toList());

        Map<Long, Long> itemCountMap = dataItemService.countByDataSetIds(dataSetIds);
        Map<Long, Long> fieldCountMap = dataSetFieldService.countByDataSetIds(dataSetIds);

        // 为每个DTO设置数据项数量和字段数量（分页列表不需要加载字段详情）
        for (DataSetDTO dto : dtoPage.getRecords()) {
            dto.setItemCount(itemCountMap.getOrDefault(dto.getId(), 0L));
            dto.setFieldCount(fieldCountMap.getOrDefault(dto.getId(), 0L));
        }

        return dtoPage;
    }

    /**
     * 获取所有数据集
     * 包含数据项数量统计
     */
    @Override
    public List<DataSetDTO> getAllDataSets() {
        LambdaQueryWrapper<DataSet> wrapper = Wrappers.lambdaQuery(DataSet.class);
        wrapper.orderByDesc(DataSet::getCreateTime);

        List<DataSet> dataSets = this.list(wrapper);

        // 批量查询关联数据，避免N+1查询问题
        List<Long> dataSetIds = dataSets.stream()
                .map(DataSet::getId)
                .collect(Collectors.toList());

        // 批量查询数据项数量
        Map<Long, Long> itemCountMap = dataItemService.countByDataSetIds(dataSetIds);

        // 批量查询字段数量
        Map<Long, Long> fieldCountMap = dataSetFieldService.countByDataSetIds(dataSetIds);

        // 批量查询字段列表（融合字段配置）
        Map<Long, List<DataField>> fieldsMap = dataSetFieldService.getByDataSetIds(dataSetIds);

        // 转换为DTO并设置额外信息
        return dataSets.stream().map(dataSet -> {
            DataSetDTO dto = new DataSetDTO();
            BeanUtil.copyProperties(dataSet, dto);
            dto.setItemCount(itemCountMap.getOrDefault(dataSet.getId(), 0L));
            dto.setFieldCount(fieldCountMap.getOrDefault(dataSet.getId(), 0L));
            dto.setFields(fieldsMap.getOrDefault(dataSet.getId(), new ArrayList<>()));
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 删除数据集
     * 检查数据集存在性和关联数据项
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDataSet(Long id) {
        DataSet dataSet = this.getById(id);
        ServiceAssert.notNull(dataSet, "数据集不存在");

        // 检查数据集中是否存在数据项
        Long itemCount = dataItemService.countByDataSetId(id);
        ServiceAssert.isTrue(itemCount == 0, "数据集中存在数据项，无法删除");

        this.removeByIdThrowEx(id);
        log.info("删除数据集成功: {}", dataSet.getName());
    }

    /**
     * 更新数据集状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, net.qrxa.model.enums.Status status) {
        ServiceAssert.notNull(id, "数据集ID不能为空");
        ServiceAssert.notNull(status, "数据集状态不能为空");

        DataSet dataSet = this.getById(id);
        ServiceAssert.notNull(dataSet, "数据集不存在");

        // 检查状态是否发生变化
        if (Objects.equals(dataSet.getStatus(), status)) {
            log.info("数据集[{}]状态已经是[{}]，无需更新", dataSet.getName(), status.getDesc());
            return;
        }

        DataSet updateDataSet = new DataSet();
        updateDataSet.setId(id);
        updateDataSet.setStatus(status);

        this.updateById(updateDataSet, true);
        log.info("更新数据集[{}]状态为[{}]成功", dataSet.getName(), status.getDesc());
    }
}
