package net.qrxa.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.qrxa.model.dto.EmailLimitDto;
import net.qrxa.model.entity.EmailLimit;

/**
 * 邮件限制服务接口
 * 提供邮件发送限制配置和自动封禁等功能
 *
 * @author qrxa
 * @date 2024/01/01
 */
public interface EmailLimitService extends IService<EmailLimit> {

    /**
     * 获取邮件发送限制配置
     * 包括每日最大发送次数、每小时最大发送次数、最小发送间隔等
     *
     * @return 邮件发送限制配置
     */
    EmailLimit getEmailLimitConfig();

    /**
     * 更新邮件限制配置
     * 可以更新发送限制和自动封禁相关配置
     *
     * @param dto 邮件限制配置DTO，包含发送限制和自动封禁相关参数
     */
    void updateEmailLimitConfig(EmailLimitDto dto);

    /**
     * 获取邮件限制配置并委托邮件记录服务进行限制检查
     *
     * @param email 邮箱地址
     */
    void checkSendLimit(String email);
}