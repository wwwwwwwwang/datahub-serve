package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.common.onnx.entity.ModelResult;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.Model;
import net.qrxa.model.enums.ModelStatus;
import net.qrxa.model.request.ModelCreateRequest;
import net.qrxa.model.request.ModelQueryRequest;
import net.qrxa.model.request.ModelUpdateRequest;
import net.qrxa.model.request.SaveDetectLogRequest;
import net.qrxa.model.response.ModelResponse;

import java.util.List;

/**
 * 模型服务接口
 * 提供模型管理相关的业务操作
 * 包括基本的CRUD操作
 *
 * @date 2024/01/01
 */
public interface ModelService extends BaseService<Model> {

    /**
     * AI检测
     *
     * @param modelId   模型ID
     * @param imagePath 图片路径
     * @return 检测结果
     */
    String chat(Long modelId, String imagePath);

    /**
     * 模型检测
     * 支持新版 DJL 推理 (返回 InferenceResult) 和旧版推理 (返回 ModelResult)
     *
     * @param modelId   模型ID
     * @param imagePath 图片路径
     * @return 检测结果 (InferenceResult 或 ModelResult)
     */
    Object detect(Long modelId, String imagePath);

    /**
     * 分页查询模型列表
     * 支持多条件查询
     *
     * @param page         分页对象
     * @param queryRequest 查询条件
     * @return 分页结果
     */
    Page<Model> pageModels(Page<Model> page, ModelQueryRequest queryRequest);

    /**
     * 获取模型详情
     *
     * @param id 模型ID
     * @return 模型详情
     */
    ModelResponse getModelById(Long id);

    /**
     * 新增模型
     *
     * @param createRequest 模型创建请求
     */
    void saveModel(ModelCreateRequest createRequest);

    /**
     * 更新模型信息
     *
     * @param updateRequest 模型更新请求
     */
    void updateModel(ModelUpdateRequest updateRequest);

    /**
     * 删除模型
     *
     * @param id 模型ID
     */
    void deleteModel(Long id);

    /**
     * 更新模型状态
     *
     * @param id     模型ID
     * @param status 新状态
     */
    void updateStatus(Long id, ModelStatus status);

    /**
     * 获取所有上线模型列表
     * 用于检测页面选择模型
     *
     * @return 上线模型列表
     */
    List<Model> getOnlineModels();

    /**
     * 手动保存检测记录
     * 由前端触发保存检测记录
     *
     * @param saveRequest 保存检测记录请求
     */
    void saveDetectLog(SaveDetectLogRequest saveRequest);

    /**
     * 比对推理结果
     * 同时使用 ONNX（旧版）和 DJL（新版）进行推理并对比结果
     *
     * @param modelId   模型ID
     * @param imagePath 图片路径
     * @return 比对结果
     */
    net.qrxa.model.response.InferenceCompareResponse compareDetect(Long modelId, String imagePath);
}
