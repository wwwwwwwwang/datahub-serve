package net.qrxa.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.OperationLogMapper;
import net.qrxa.model.dto.OperationLogDTO;
import net.qrxa.model.entity.OperationLog;
import net.qrxa.service.OperationLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl extends BaseServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    /**
     * 分页查询操作日志
     *
     * @param page 分页参数
     * @param dto 查询条件，包含操作模块、业务类型、操作状态、操作人员和时间范围等
     * @return 分页结果
     */
    @Override
    public Page<OperationLog> page(Page<OperationLog> page, OperationLogDTO dto) {
        // 创建查询条件构造器
        LambdaQueryWrapper<OperationLog> queryWrapper = Wrappers.lambdaQuery(OperationLog.class);

        // 添加查询条件，使用条件构造器的链式调用方式
        if (Objects.nonNull(dto)) {
            queryWrapper.like(StrUtil.isNotBlank(dto.getTitle()),
                            OperationLog::getTitle, dto.getTitle())
                    .eq(Objects.nonNull(dto.getBusinessType()),
                            OperationLog::getBusinessType, dto.getBusinessType())
                    .eq(Objects.nonNull(dto.getStatus()),
                            OperationLog::getStatus, dto.getStatus())
                    .eq(Objects.nonNull(dto.getOperatorType()),
                            OperationLog::getOperatorType, dto.getOperatorType())
                    .like(StrUtil.isNotBlank(dto.getOperName()),
                            OperationLog::getOperName, dto.getOperName())
                    .like(StrUtil.isNotBlank(dto.getOperIp()),
                            OperationLog::getOperIp, dto.getOperIp())
                    .like(StrUtil.isNotBlank(dto.getRequestMethod()),
                            OperationLog::getRequestMethod, dto.getRequestMethod())
                    .like(StrUtil.isNotBlank(dto.getRequestUrl()),
                            OperationLog::getRequestUrl, dto.getRequestUrl())
                    .ge(Objects.nonNull(dto.getStartTime()),
                            OperationLog::getOperTime, dto.getStartTime())
                    .le(Objects.nonNull(dto.getEndTime()),
                            OperationLog::getOperTime, dto.getEndTime());
        }

        // 按操作时间降序排序
        queryWrapper.orderByDesc(OperationLog::getOperTime);

        // 执行分页查询并返回结果
        return page(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cleanOperationLog() {
        baseMapper.delete(null);
    }

    @Async
    @Override
    public void asyncSaveOperationLog(OperationLog operationLog) {
        save(operationLog);
    }
}