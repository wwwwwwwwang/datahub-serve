package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.ModelCheckLogMapper;
import net.qrxa.model.entity.ModelCheckLog;
import net.qrxa.model.request.ModelCheckLogQueryRequest;
import net.qrxa.model.response.ModelCheckLogResponse;
import net.qrxa.service.ModelCheckLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * 模型检测记录服务实现类
 * 提供模型检测记录相关的业务逻辑实现
 *
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelCheckLogServiceImpl extends BaseServiceImpl<ModelCheckLogMapper, ModelCheckLog> implements ModelCheckLogService {

    /**
     * 分页查询模型检测记录列表
     *
     * @param page         分页对象
     * @param queryRequest 查询条件
     * @return 分页结果
     */
    @Override
    public Page<ModelCheckLog> pageModelCheckLogs(Page<ModelCheckLog> page, ModelCheckLogQueryRequest queryRequest) {
        LambdaQueryWrapper<ModelCheckLog> wrapper = Wrappers.lambdaQuery();
        if (Objects.nonNull(queryRequest)) {
            // 如果角色非管理员，则只能查看自己创建的记录
            if (!SecurityUtils.isAdmin()) {
                wrapper.eq(ModelCheckLog::getCreateBy, SecurityUtils.getCurrentUserId());
            }
            wrapper.like(StrUtil.isNotBlank(queryRequest.getModelName()), ModelCheckLog::getModelName, queryRequest.getModelName())
                    .like(StrUtil.isNotBlank(queryRequest.getModelPath()), ModelCheckLog::getModelPath, queryRequest.getModelPath())
                    .ge(Objects.nonNull(queryRequest.getStartTime()), ModelCheckLog::getCreateTime, queryRequest.getStartTime())
                    .le(Objects.nonNull(queryRequest.getEndTime()), ModelCheckLog::getCreateTime, queryRequest.getEndTime())
                    .orderByDesc(ModelCheckLog::getId);
        }
        return page(page, wrapper);
    }

    /**
     * 根据记录ID获取模型检测记录详情
     *
     * @param id 记录ID
     * @return 记录详情
     */
    @Override
    public ModelCheckLogResponse getModelCheckLogById(Long id) {
        ModelCheckLog log = getById(id);
        ServiceAssert.notNull(log, "检测记录不存在");

        ModelCheckLogResponse response = new ModelCheckLogResponse();
        BeanUtil.copyProperties(log, response);
        return response;
    }

    /**
     * 记录模型检测日志
     *
     * @param modelName   模型名称
     * @param modelPath   模型路径
     * @param input       输入
     * @param output      输出
     * @param resultImage 结果图片
     */
    @Override
    @Transactional
    public void recordModelCheckLog(String modelName, String modelPath, String input, String output, String resultImage) {
        ServiceAssert.notEmpty(modelName, "模型名称不能为空");
        ServiceAssert.notEmpty(modelPath, "模型路径不能为空");

        ModelCheckLog checkLog = new ModelCheckLog();
        checkLog.setModelName(modelName);
        checkLog.setModelPath(modelPath);
        checkLog.setInput(input);
        checkLog.setOutput(output);
        checkLog.setResultImage(resultImage);

        save(checkLog);
        log.info("模型检测记录已保存 - 模型[{}], 路径[{}], 检测图片[{}]", modelName, modelPath, input);
    }
}
