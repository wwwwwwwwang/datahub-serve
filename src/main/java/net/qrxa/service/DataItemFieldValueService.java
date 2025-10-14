package net.qrxa.service;

import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.DataItemFieldValue;

import java.util.List;

/**
 * 数据项字段值服务接口
 * 提供数据项字段值管理相关的业务操作
 *
 * @date 2024/01/01
 */
public interface DataItemFieldValueService extends BaseService<DataItemFieldValue> {

    /**
     * 根据数据项ID获取字段值
     *
     * @param dataItemId 数据项ID
     * @return 字段值列表
     */
    List<DataItemFieldValue> getByDataItemId(Long dataItemId);

    /**
     * 根据数据项ID删除字段值
     *
     * @param dataItemId 数据项ID
     */
    void deleteByDataItemId(Long dataItemId);

    /**
     * 根据字段ID获取字段值
     *
     * @param fieldId 字段ID
     * @return 字段值列表
     */
    List<DataItemFieldValue> getByFieldId(Long fieldId);
}
