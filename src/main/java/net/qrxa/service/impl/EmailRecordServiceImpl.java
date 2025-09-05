package net.qrxa.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.EmailRecordMapper;
import net.qrxa.model.dto.EmailRecordDto;
import net.qrxa.model.entity.EmailLimit;
import net.qrxa.model.entity.EmailRecord;
import net.qrxa.model.request.EmailRecordRequest;
import net.qrxa.model.request.EmailTimeRangeRequest;
import net.qrxa.service.EmailRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 邮件发送记录服务实现类
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Service
public class EmailRecordServiceImpl extends BaseServiceImpl<EmailRecordMapper, EmailRecord> implements EmailRecordService {

    /**
     * 记录邮件发送
     * 将邮件发送记录保存到数据库中
     *
     * @param request 邮件发送记录请求对象，包含邮箱、主题、内容等信息
     */
    @Override
    public void recordEmailSend(EmailRecordRequest request) {
        // 参数校验
        ServiceAssert.notNull(request, "请求参数不能为空");
        ServiceAssert.hasText(request.getEmail(), "邮箱不能为空");
        ServiceAssert.hasText(request.getSubject(), "邮件主题不能为空");
        ServiceAssert.hasText(request.getContent(), "邮件内容不能为空");

        // 创建邮件记录实体
        EmailRecord record = new EmailRecord();
        record.setEmail(request.getEmail());
        record.setSubject(request.getSubject());
        record.setContent(request.getContent());
        record.setStatus(true);
        record.setErrorMsg(request.getErrorMsg());
        record.setIp(request.getIp());
        record.setCreateTime(new Date());

        // 保存到数据库
        save(record);
    }

    /**
     * 获取指定时间范围内的发送记录
     * 根据开始时间和结束时间查询邮件发送记录
     *
     * @param request 邮件时间范围查询请求，包含开始时间和结束时间
     * @return 符合条件的邮件发送记录列表
     */
    @Override
    public List<EmailRecord> getRecordsByTimeRange(EmailTimeRangeRequest request) {
        // 参数校验
        ServiceAssert.notNull(request, "请求参数不能为空");
        ServiceAssert.notNull(request.getStartTime(), "开始时间不能为空");
        ServiceAssert.notNull(request.getEndTime(), "结束时间不能为空");
        ServiceAssert.isTrue(request.getStartTime().before(request.getEndTime()), "开始时间必须早于结束时间");

        // 构建查询条件
        LambdaQueryWrapper<EmailRecord> wrapper = Wrappers.lambdaQuery();
        wrapper.ge(EmailRecord::getCreateTime, request.getStartTime())
               .le(EmailRecord::getCreateTime, request.getEndTime());

        // 执行查询并返回结果
        return list(wrapper);
    }

    /**
     * 获取指定邮箱的最近一条发送记录
     * 根据邮箱地址查询最近的一条发送记录
     *
     * @param email 邮箱地址
     * @return 最近的一条邮件发送记录，如果不存在则返回null
     */
    @Override
    public EmailRecord getLastRecord(String email) {
        // 参数校验
        ServiceAssert.hasText(email, "邮箱不能为空");

        // 构建查询条件，按创建时间降序排序并只取第一条
        LambdaQueryWrapper<EmailRecord> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(EmailRecord::getEmail, email)
               .orderByDesc(EmailRecord::getCreateTime)
               .last("LIMIT 1");

        // 执行查询并返回结果
        return getOne(wrapper);
    }

    /**
     * 获取指定时间范围内的发送次数
     * 根据邮箱地址、开始时间和结束时间统计发送次数
     *
     * @param request 邮件时间范围查询请求，包含邮箱地址、开始时间和结束时间
     * @return 发送次数
     */
    @Override
    public long getSendCountByTimeRange(EmailTimeRangeRequest request) {
        // 参数校验
        ServiceAssert.notNull(request, "请求参数不能为空");
        ServiceAssert.notEmpty(request.getEmail(), "邮箱不能为空");
        ServiceAssert.notNull(request.getStartTime(), "开始时间不能为空");
        ServiceAssert.notNull(request.getEndTime(), "结束时间不能为空");
        ServiceAssert.isTrue(request.getStartTime().before(request.getEndTime()), "开始时间必须早于结束时间");

        // 构建查询条件
        LambdaQueryWrapper<EmailRecord> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(EmailRecord::getEmail, request.getEmail())
               .ge(EmailRecord::getCreateTime, request.getStartTime())
               .le(EmailRecord::getCreateTime, request.getEndTime());

        // 执行统计查询并返回结果
        return count(wrapper);
    }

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
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordEmailSend(String email, String subject, String content, boolean success, String errorMsg, String ip) {
        ServiceAssert.hasText(email, "收件人邮箱不能为空");
        ServiceAssert.hasText(subject, "邮件主题不能为空");

        EmailRecordRequest request = new EmailRecordRequest();
        request.setEmail(email);
        request.setSubject(subject);
        request.setContent(content);
        request.setSuccess(success);
        request.setErrorMsg(errorMsg);
        request.setIp(ip);
        recordEmailSend(request);
    }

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
    @Override
    public void checkSendLimit(String email, EmailLimit limitConfig) {
        ServiceAssert.hasText(email, "邮箱地址不能为空");
        ServiceAssert.notNull(limitConfig, "邮件限制配置不能为空");

        Date now = new Date();

        // 检查每小时限制
        Date oneHourAgo = new Date(now.getTime() - SystemConstants.Time.ONE_HOUR_MILLIS);
        EmailTimeRangeRequest hourlyRequest = new EmailTimeRangeRequest();
        hourlyRequest.setEmail(email);
        hourlyRequest.setStartTime(oneHourAgo);
        hourlyRequest.setEndTime(now);
        long hourlyCount = getSendCountByTimeRange(hourlyRequest);

        if (hourlyCount >= limitConfig.getMaxPerHour()) {
            // 计算下一个整点小时
            Calendar nextHour = Calendar.getInstance();
            nextHour.add(Calendar.HOUR_OF_DAY, 1);
            nextHour.set(Calendar.MINUTE, 0);
            nextHour.set(Calendar.SECOND, 0);

            // 使用Hutool格式化下一次可发送时间
            String nextSendTime = DateUtil.format(nextHour.getTime(), "yyyy-MM-dd HH:mm:ss");

            ServiceAssert.isFalse(
                true,
                String.format("邮箱 %s 每小时发送次数(%d)已达到限制(%d)，下次可发送时间: %s",
                    email, hourlyCount, limitConfig.getMaxPerHour(), nextSendTime)
            );
        }

        // 检查每日限制
        Date oneDayAgo = new Date(now.getTime() - SystemConstants.Time.ONE_DAY_MILLIS);
        EmailTimeRangeRequest dailyRequest = new EmailTimeRangeRequest();
        dailyRequest.setEmail(email);
        dailyRequest.setStartTime(oneDayAgo);
        dailyRequest.setEndTime(now);
        long dailyCount = getSendCountByTimeRange(dailyRequest);

        // 计算明天的零点时间
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        tomorrow.set(Calendar.HOUR_OF_DAY, 0);
        tomorrow.set(Calendar.MINUTE, 0);
        tomorrow.set(Calendar.SECOND, 0);

        // 使用Hutool格式化下一次可发送时间
        String dailyLimitNextSendTime = DateUtil.format(tomorrow.getTime(), "yyyy-MM-dd HH:mm:ss");

        // 使用断言检查每日限制
        ServiceAssert.isFalse(
            dailyCount >= limitConfig.getMaxPerDay(),
            String.format("邮箱 %s 每日发送次数(%d)已达到限制(%d)，下次可发送时间: %s",
                email, dailyCount, limitConfig.getMaxPerDay(), dailyLimitNextSendTime)
        );

        // 检查最小发送间隔
        EmailRecord lastRecord = getLastRecord(email);
        if (lastRecord != null) {
            long secondsSinceLastSend = (now.getTime() - lastRecord.getCreateTime().getTime()) / 1000;
            long remainingSeconds = limitConfig.getMinInterval() - secondsSinceLastSend;

            if (secondsSinceLastSend < limitConfig.getMinInterval()) {
                // 计算下一次可发送的具体时间
                Date nextSendDate = new Date(lastRecord.getCreateTime().getTime() + limitConfig.getMinInterval() * 1000);

                // 使用Hutool格式化下一次可发送时间
                String intervalNextSendTime = DateUtil.format(nextSendDate, "yyyy-MM-dd HH:mm:ss");

                ServiceAssert.isFalse(
                    secondsSinceLastSend < limitConfig.getMinInterval(),
                    String.format("邮箱 %s 发送过于频繁，下次可发送时间: %s (需等待 %d 秒)",
                        email, intervalNextSendTime, remainingSeconds > 0 ? remainingSeconds : 0)
                );
            }
        }
    }

    /**
     * 分页查询邮件发送记录
     * 支持根据邮箱地址、主题、发送状态和时间范围进行条件过滤
     *
     * @param page 分页参数，包含页码和每页大小
     * @param dto 查询条件，包含邮箱地址、主题、发送状态和时间范围
     * @return 分页结果，包含邮件发送记录列表和分页信息
     */
    @Override
    public Page<EmailRecord> page(Page<EmailRecord> page, EmailRecordDto dto) {
        // 参数校验
        ServiceAssert.notNull(page, "分页参数不能为空");

        // 创建查询条件构造器
        LambdaQueryWrapper<EmailRecord> wrapper = Wrappers.lambdaQuery();

        if(Objects.nonNull(dto)){
            // 添加查询条件，使用条件构造器的链式调用方式
            wrapper.like(StrUtil.isNotBlank(dto.getEmail()),
                            EmailRecord::getEmail, dto.getEmail())
                    .like(StrUtil.isNotBlank(dto.getSubject()),
                            EmailRecord::getSubject, dto.getSubject())
                    .eq(Objects.nonNull(dto.getStatus()),
                            EmailRecord::getStatus, dto.getStatus())
                    .ge(Objects.nonNull(dto.getStartTime()),
                            EmailRecord::getCreateTime, dto.getStartTime())
                    .le(Objects.nonNull(dto.getEndTime()),
                            EmailRecord::getCreateTime, dto.getEndTime());
        }
        wrapper.orderByDesc(EmailRecord::getCreateTime); // 始终按创建时间降序排序

        // 执行分页查询并返回结果
        return page(page, wrapper);
    }
}