package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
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
import net.qrxa.model.request.DataFieldCreateRequest;
import net.qrxa.model.request.DataFieldQueryRequest;
import net.qrxa.model.request.DataFieldUpdateRequest;
import net.qrxa.service.DataFieldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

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

}
