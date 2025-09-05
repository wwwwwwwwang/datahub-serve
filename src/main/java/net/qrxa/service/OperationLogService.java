package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.dto.OperationLogDto;
import net.qrxa.model.entity.OperationLog;

public interface OperationLogService extends BaseService<OperationLog> {
    /**
     * 分页查询操作日志
     *
     * @param page 分页参数
     * @param dto 查询条件，包含操作模块、业务类型、操作状态、操作人员和时间范围等
     * @return 分页结果
     */
    Page<OperationLog> page(Page<OperationLog> page, OperationLogDto dto);

    /**
     * 清空操作日志
     */
    void cleanOperationLog();

    /**
     * 异步保存操作日志
     */
    void asyncSaveOperationLog(OperationLog operationLog);
}