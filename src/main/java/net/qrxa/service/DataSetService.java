package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.dto.DataSetDTO;
import net.qrxa.model.entity.DataSet;
import net.qrxa.model.enums.Status;
import net.qrxa.model.request.DataSetCreateRequest;
import net.qrxa.model.request.DataSetQueryRequest;
import net.qrxa.model.request.DataSetUpdateRequest;

import java.util.List;

/**
 * 数据集服务接口
 * 提供数据集管理相关的业务操作
 * 包括数据集的CRUD操作和模板配置
 *
 * @date 2024/01/01
 */
public interface DataSetService extends BaseService<DataSet> {

    /**
     * 创建数据集
     *
     * @param request 创建请求
     */
    void createDataSet(DataSetCreateRequest request);

    /**
     * 更新数据集
     *
     * @param request 更新请求
     */
    void updateDataSet(DataSetUpdateRequest request);

    /**
     * 根据ID获取数据集详情
     * 包含完整的字段信息和数据项数量
     *
     * @param id 数据集ID
     * @return 数据集详情DTO
     */
    DataSetDTO getDataSetById(Long id);

    /**
     * 根据编码获取数据集
     *
     * @param code 数据集编码
     * @return 数据集实体
     */
    DataSet getByCode(String code);

    /**
     * 分页查询数据集列表
     *
     * @param page    分页对象
     * @param request 查询请求
     * @return 分页结果
     */
    Page<DataSetDTO> pageDataSets(Page<DataSet> page, DataSetQueryRequest request);

    /**
     * 获取所有数据集
     *
     * @return 数据集列表
     */
    List<DataSetDTO> getAllDataSets();

    /**
     * 根据ID删除数据集
     *
     * @param id 数据集ID
     */
    void deleteDataSet(Long id);

    /**
     * 更新数据集状态
     *
     * @param id     数据集ID
     * @param status 状态
     */
    void updateStatus(Long id, Status status);
}
