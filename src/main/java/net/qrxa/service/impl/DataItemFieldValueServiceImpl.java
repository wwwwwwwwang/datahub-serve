package net.qrxa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.DataItemFieldValueMapper;
import net.qrxa.model.entity.DataItemFieldValue;
import net.qrxa.service.DataItemFieldValueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 数据项字段值服务实现类
 * 提供数据项字段值管理相关的业务逻辑实现
 *
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataItemFieldValueServiceImpl extends BaseServiceImpl<DataItemFieldValueMapper, DataItemFieldValue>
        implements DataItemFieldValueService {

    /**
     * 根据数据项ID获取所有字段值
     */
    @Override
    public List<DataItemFieldValue> getByDataItemId(Long dataItemId) {
        LambdaQueryWrapper<DataItemFieldValue> wrapper = Wrappers.lambdaQuery(DataItemFieldValue.class);
        wrapper.eq(DataItemFieldValue::getDataItemId, dataItemId);
        return this.list(wrapper);
    }

    /**
     * 根据数据项ID删除所有关联的字段值
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByDataItemId(Long dataItemId) {
        LambdaQueryWrapper<DataItemFieldValue> wrapper = Wrappers.lambdaQuery(DataItemFieldValue.class);
        wrapper.eq(DataItemFieldValue::getDataItemId, dataItemId);
        ServiceAssert.isTrue(this.remove(wrapper), "字段值删除失败");
    }

    /**
     * 根据字段ID获取所有关联的数据项字段值
     */
    @Override
    public List<DataItemFieldValue> getByFieldId(Long fieldId) {
        LambdaQueryWrapper<DataItemFieldValue> wrapper = Wrappers.lambdaQuery(DataItemFieldValue.class);
        wrapper.eq(DataItemFieldValue::getFieldId, fieldId);
        return this.list(wrapper);
    }
}
