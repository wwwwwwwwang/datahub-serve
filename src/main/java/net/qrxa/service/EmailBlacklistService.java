package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.dto.EmailBlacklistDto;
import net.qrxa.model.entity.EmailBlacklist;
import net.qrxa.model.enums.BlacklistTypeEnum;
import net.qrxa.model.request.AddBlacklistRequest;
import net.qrxa.model.request.BatchBlacklistRequest;
import net.qrxa.model.request.BlacklistQueryRequest;


/**
 * 邮件黑名单服务接口
 * 提供黑名单的增删改查等功能
 *
 * @author qrxa
 * @date 2024/01/01
 */
public interface EmailBlacklistService extends BaseService<EmailBlacklist> {

    /**
     * 添加黑名单记录
     *
     * @param request 添加黑名单请求
     */
    void addBlacklist(AddBlacklistRequest request);

    /**
     * 移除黑名单记录
     *
     * @param request 黑名单查询请求
     */
    void removeBlacklist(BlacklistQueryRequest request);

    /**
     * 检查是否在黑名单中
     *
     * @param type 黑名单类型（EMAIL/DOMAIN/IP）
     * @param value 要检查的值（邮箱地址、域名或IP）
     * @return true表示在黑名单中，false表示不在
     */
    boolean isBlacklisted(BlacklistTypeEnum type, String value);

    /**
     * 分页查询黑名单记录
     *
     * @param page 分页参数
     * @param dto 查询条件，包含黑名单类型、值、原因和时间范围等
     * @return 分页结果
     */
    Page<EmailBlacklist> page(Page<EmailBlacklist> page, EmailBlacklistDto dto);

    /**
     * 异步执行自动封禁检查
     * 根据失败记录和阈值自动将符合条件的邮箱加入黑名单
     *
     * @param failureThreshold 失败阈值
     */
    void executeAutoBlockCheckAsync(Integer failureThreshold);
}