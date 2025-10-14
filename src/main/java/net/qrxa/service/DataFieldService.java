package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.request.DataFieldCreateRequest;
import net.qrxa.model.request.DataFieldQueryRequest;
import net.qrxa.model.request.DataFieldUpdateRequest;

import java.util.List;

/**
 * 数据字段服务接口
 * 提供数据字段管理相关的业务操作
 * 包括字段的CRUD操作和类型管理
 *
 * @date 2024/01/01
 */
public interface DataFieldService extends BaseService<DataField> {

    /**
     * 创建数据字段
     *
     * @param request 创建请求
     */
    void createDataField(DataFieldCreateRequest request);

    /**
     * 更新数据字段
     *
     * @param request 数据字段更新请求
     */
    void updateDataField(DataFieldUpdateRequest request);

    /**
     * 根据ID获取数据字段
     *
     * @param id 字段ID
     * @return 字段实体
     */
    DataField getDataFieldById(Long id);

    /**
     * 根据编码获取字段
     *
     * @param code 字段编码
     * @return 字段实体
     */
    DataField getByCode(String code);

    /**
     * 分页查询数据字段列表
     *
     * @param page    分页对象
     * @param request 查询条件
     * @return 分页结果
     */
    Page<DataField> pageDataFields(Page<DataField> page, DataFieldQueryRequest request);

    /**
     * 获取所有数据字段
     *
     * @return 字段列表
     */
    List<DataField> getAllDataFields();

    /**
     * 根据ID删除数据字段
     *
     * @param id 字段ID
     */
    void deleteDataField(Long id);

}
