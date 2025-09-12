package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.ModelCheckLog;
import net.qrxa.model.request.ModelCheckLogQueryRequest;
import net.qrxa.model.response.ModelCheckLogResponse;

/**
 * 模型检测记录服务接口
 * 提供模型检测记录相关的业务操作
 * 包括基本的CRUD操作
 *
 * @date 2024/01/01
 */
public interface ModelCheckLogService extends BaseService<ModelCheckLog> {

    /**
     * 分页查询模型检测记录列表
     * 支持多条件查询
     *
     * @param page         分页对象
     * @param queryRequest 查询条件
     * @return 分页结果
     */
    Page<ModelCheckLog> pageModelCheckLogs(Page<ModelCheckLog> page, ModelCheckLogQueryRequest queryRequest);

    /**
     * 获取模型检测记录详情
     *
     * @param id 记录ID
     * @return 记录详情
     */
    ModelCheckLogResponse getModelCheckLogById(Long id);

    /**
     * 记录模型检测日志
     *
     * @param modelName   模型名称
     * @param modelPath   模型路径
     * @param input       输入
     * @param output      输出
     * @param resultImage 结果图片
     */
    void recordModelCheckLog(String modelName, String modelPath, String input, String output, String resultImage);
}
