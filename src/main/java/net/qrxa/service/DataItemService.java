package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.DataItem;
import net.qrxa.model.request.DataItemCreateRequest;
import net.qrxa.model.request.DataItemImportConfirmRequest;
import net.qrxa.model.request.DataItemQueryRequest;
import net.qrxa.model.request.DataItemUpdateRequest;
import net.qrxa.model.response.DataItemDetailResponse;
import net.qrxa.model.response.DataItemImportPreviewResponse;
import net.qrxa.model.response.DataItemImportResultResponse;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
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
     * 根据ID获取数据项详情（包含完整的字段信息）
     * 返回的字段值列表包含字段ID、字段名称、字段编码和字段值
     * 适用于前端直接展示，无需额外查询字段信息
     *
     * @param id 数据项ID
     * @return 数据项详情响应，包含完整的字段信息
     */
    DataItemDetailResponse getDataItemDetail(Long id);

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

    /**
     * 生成数据项导入模板
     * 根据数据集ID查询关联的字段，生成Excel导入模板
     *
     * @param dataSetId 数据集ID
     * @param response  HTTP响应
     */
    void generateImportTemplate(Long dataSetId, HttpServletResponse response);

    /**
     * 预览导入数据
     * 解析上传的Excel文件，验证数据和字段的合法性，返回给前端确认
     *
     * @param dataSetId 数据集ID
     * @param file      Excel文件
     * @return 导入预览响应
     */
    DataItemImportPreviewResponse previewImport(Long dataSetId, MultipartFile file);

    /**
     * 确认导入数据
     * 将用户确认后的数据批量入库
     *
     * @param request 导入确认请求
     * @return 导入结果响应
     */
    DataItemImportResultResponse confirmImport(DataItemImportConfirmRequest request);

    /**
     * 导出数据项
     * 根据查询条件导出数据项到Excel
     *
     * @param request  查询条件
     * @param response HTTP响应
     */
    void exportDataItems(DataItemQueryRequest request, HttpServletResponse response);
}
