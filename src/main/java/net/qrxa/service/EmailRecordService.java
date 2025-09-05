package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.dto.EmailRecordDto;
import net.qrxa.model.entity.EmailLimit;
import net.qrxa.model.entity.EmailRecord;
import net.qrxa.model.request.EmailRecordRequest;
import net.qrxa.model.request.EmailTimeRangeRequest;

import java.util.List;

/**
 * 邮件发送记录服务接口
 * 提供邮件发送记录的增删改查等功能
 *
 * @author qrxa
 * @date 2024/01/01
 */
public interface EmailRecordService extends BaseService<EmailRecord> {

    /**
     * 记录邮件发送
     *
     * @param request 邮件发送记录请求
     */
    void recordEmailSend(EmailRecordRequest request);

    /**
     * 获取指定时间范围内的发送记录
     *
     * @param request 邮件时间范围查询请求
     * @return 发送记录列表
     */
    List<EmailRecord> getRecordsByTimeRange(EmailTimeRangeRequest request);

    /**
     * 获取最近的发送记录
     *
     * @param email 邮箱地址
     * @return 最近的发送记录
     */
    EmailRecord getLastRecord(String email);

    /**
     * 获取指定时间范围内的发送次数
     *
     * @param request 邮件时间范围查询请求
     * @return 发送次数
     */
    long getSendCountByTimeRange(EmailTimeRangeRequest request);

    /**
     * 记录邮件发送记录
     * 记录每次发送的详细信息，包括发送状态、错误信息等
     *
     * @param email 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param success 发送是否成功
     * @param errorMsg 错误信息（如果发送失败）
     * @param ip 发送者IP
     */
    void recordEmailSend(String email, String subject, String content, boolean success, String errorMsg, String ip);

    /**
     * 检查邮件发送限制
     * 检查包括：
     * 1. 每小时发送次数限制
     * 2. 每日发送次数限制
     * 3. 最小发送间隔限制
     * 如果超过限制，将抛出ServiceIllegalArgumentException异常，包含详细的限制信息
     *
     * @param email 邮箱地址
     * @param limitConfig 邮件限制配置
     */
    void checkSendLimit(String email, EmailLimit limitConfig);

    /**
     * 分页查询邮件发送记录
     *
     * @param page 分页参数
     * @param dto 查询条件，包含邮箱、主题、状态和时间范围
     * @return 分页结果
     */
    Page<EmailRecord> page(Page<EmailRecord> page, EmailRecordDto dto);
}