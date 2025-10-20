package net.qrxa.service;

import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.dto.DataItemFieldValueDto;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.entity.DataItemFieldValue;
import net.qrxa.model.entity.DataSetField;
import net.qrxa.model.request.DataSetFieldAddRequest;
import net.qrxa.model.request.DataSetFieldRemoveRequest;
import net.qrxa.model.request.DataSetFieldUpdateRequest;

import java.util.List;
import java.util.Map;

/**
 * 数据集字段服务接口
 * 提供数据集字段管理相关的业务操作
 * 管理数据集与字段的关联关系
 *
 * @date 2024/01/01
 */
public interface DataSetFieldService extends BaseService<DataSetField> {

    /**
     * 获取数据集的字段列表
     * 返回数据集已关联的字段详细信息
     *
     * @param dataSetId 数据集ID
     * @return 字段列表
     */
    List<DataField> getFieldsByDataSetId(Long dataSetId);

    /**
     * 添加字段到数据集
     * 只创建基本的关联关系，其他配置字段后续单独设置
     * 支持单个或批量添加
     *
     * @param request 添加请求
     */
    void addFields(DataSetFieldAddRequest request);

    /**
     * 从数据集移除字段
     * 支持单个或批量移除
     *
     * @param request 移除请求
     */
    void removeFields(DataSetFieldRemoveRequest request);

    /**
     * 更新数据集字段配置
     * 更新指定字段在数据集中的配置信息（是否必填、排序、默认值、备注）
     *
     * @param request 更新请求
     */
    void updateFieldConfig(DataSetFieldUpdateRequest request);

    /**
     * 根据数据集ID获取字段列表（融合字段配置）
     * 通过DataSetField关联查询，优先使用字段配置覆盖字段默认配置
     *
     * @param dataSetId 数据集ID
     * @return 融合了字段配置的字段列表
     */
    List<DataField> getByDataSetId(Long dataSetId);

    /**
     * 批量根据数据集ID获取字段列表（融合字段配置）
     * 通过DataSetField关联查询，优先使用字段配置覆盖字段默认配置
     *
     * @param dataSetIds 数据集ID列表
     * @return 数据集ID到融合了字段配置的字段列表的映射
     */
    Map<Long, List<DataField>> getByDataSetIds(List<Long> dataSetIds);

    /**
     * 将字段值列表转换为包含完整字段信息的 DTO 列表
     * 该方法负责：
     * 1. 获取数据集的所有字段配置
     * 2. 将字段值与字段定义进行关联
     * 3. 构建包含完整字段元数据的 DTO
     * 4. 过滤已删除的字段并按排序返回
     *
     * @param dataSetId   数据集ID
     * @param fieldValues 字段值列表
     * @return 包含完整字段信息的 DTO 列表
     */
    List<DataItemFieldValueDto> convertToFieldValueDtos(Long dataSetId, List<DataItemFieldValue> fieldValues);
}
