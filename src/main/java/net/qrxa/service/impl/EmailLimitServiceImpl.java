package net.qrxa.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.mapper.EmailLimitMapper;
import net.qrxa.model.dto.EmailLimitDto;
import net.qrxa.model.entity.EmailLimit;
import net.qrxa.service.EmailLimitService;
import net.qrxa.service.EmailBlacklistService;
import net.qrxa.service.EmailRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 邮件管理服务实现类
 * 实现邮件发送限制、黑名单管理和发送记录等功能
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailLimitServiceImpl extends ServiceImpl<EmailLimitMapper, EmailLimit> implements EmailLimitService {

    private final EmailBlacklistService emailBlacklistService;
    private final EmailRecordService emailRecordService;

    /**
     * 获取邮件发送限制配置
     * 从数据库中查询配置信息
     *
     * @return 邮件发送限制配置
     */
    @Override
    public EmailLimit getEmailLimitConfig() {
        return this.getOne(Wrappers.lambdaQuery());
    }

    /**
     * 更新邮件限制配置
     * 根据请求更新配置信息，包括发送限制和自动封禁相关配置
     * 参数的合法性校验由DTO中的注解完成
     *
     * @param dto 邮件限制配置DTO，包含发送限制和自动封禁相关参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEmailLimitConfig(EmailLimitDto dto) {
        log.info("开始更新邮件限制配置: {}", dto);

        // 参数校验
        ServiceAssert.notNull(dto, "邮件限制配置参数不能为空");

        // 获取当前配置
        EmailLimit config = this.getEmailLimitConfig();
        ServiceAssert.notNull(config, "邮件限制配置不存在");

        boolean configChanged = false;

        // 更新发送限制相关配置
        if (dto.getMaxPerDay() != null) {
            config.setMaxPerDay(dto.getMaxPerDay());
            configChanged = true;
        }

        if (dto.getMaxPerHour() != null) {
            config.setMaxPerHour(dto.getMaxPerHour());
            configChanged = true;
        }

        if (dto.getMinInterval() != null) {
            config.setMinInterval(dto.getMinInterval());
            configChanged = true;
        }

        // 更新自动封禁相关配置
        if (dto.getEnableAutoBlock() != null) {
            config.setEnableAutoBlock(dto.getEnableAutoBlock());
            configChanged = true;
        }

        if (dto.getFailureThreshold() != null) {
            config.setFailureThreshold(dto.getFailureThreshold());
            configChanged = true;
        }

        // 保存配置更新
        if (configChanged) {
            boolean success = this.updateById(config);
            ServiceAssert.isTrue(success, "更新邮件限制配置失败");
            log.info("邮件限制配置更新成功");
        } else {
            log.info("没有配置项需要更新");
            return;
        }

        // 如果启用了自动封禁，通过黑名单服务异步执行一次封禁检查
        if (Boolean.TRUE.equals(config.getEnableAutoBlock())) {
            try {
                emailBlacklistService.executeAutoBlockCheckAsync(config.getFailureThreshold());
                log.info("已触发异步自动封禁检查任务");
            } catch (Exception e) {
                log.warn("触发异步自动封禁检查任务失败，但不影响配置更新: {}", e.getMessage());
            }
        }
    }







    /**
     * 获取邮件限制配置并委托邮件记录服务进行限制检查
     *
     * @param email 邮箱地址
     */
    public void checkSendLimit(String email) {
        ServiceAssert.hasText(email, "邮箱地址不能为空");

        // 获取邮件限制配置
        EmailLimit limit = this.getEmailLimitConfig();
        ServiceAssert.notNull(limit, "邮件限制配置不存在");

        // 委托邮件记录服务进行限制检查
        emailRecordService.checkSendLimit(email, limit);
    }
}