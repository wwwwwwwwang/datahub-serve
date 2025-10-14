package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.DataItem;
import net.qrxa.model.request.DataItemCreateRequest;
import net.qrxa.model.request.DataItemQueryRequest;
import net.qrxa.model.request.DataItemUpdateRequest;

import java.util.List;
import java.util.Map;

/**
 * 数据项服务接口
 * 提供数据项管理相关的业务操作
 * 包括数据项的CRUD操作和字段值管理
 *
 * @date 2024/01/01
 */
public interface DataItemService extends BaseService<DataItem> {

    /**
     * 创建数据项及其字段值
     *
     * @param request 包含数据项信息和字段值的创建请求
     */
    void createDataItem(DataItemCreateRequest request);

    /**
     * 更新数据项及其字段值
     *
     * @param request 包含数据项信息和字段值的更新请求
     */
    void updateDataItem(DataItemUpdateRequest request);

    /**
     * 根据ID获取数据项及其字段值
     *
     * @param id 数据项ID
     * @return 包含字段值的数据项
     */
    DataItemCreateRequest getDataItemById(Long id);

    /**
     * 分页查询数据项
     *
     * @param page    分页对象
     * @param request 查询条件
     * @return 分页结果
     */
    Page<DataItem> pageDataItems(Page<DataItem> page, DataItemQueryRequest request);

    /**
     * 根据数据集ID获取数据项
     *
     * @param dataSetId 数据集ID
     * @return 数据项列表
     */
    List<DataItem> getByDataSetId(Long dataSetId);

    /**
     * 删除数据项及其字段值
     *
     * @param id 数据项ID
     */
    void deleteDataItem(Long id);

    /**
     * 根据数据集ID统计数据项数量
     *
     * @param dataSetId 数据集ID
     * @return 数据项数量
     */
    Long countByDataSetId(Long dataSetId);

    /**
     * 批量查询数据集的数据项数量
     *
     * @param dataSetIds 数据集ID列表
     * @return 数据集ID到数据项数量的映射
     */
    Map<Long, Long> countByDataSetIds(List<Long> dataSetIds);
}
