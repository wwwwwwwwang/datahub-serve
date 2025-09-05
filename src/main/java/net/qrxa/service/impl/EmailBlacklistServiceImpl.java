package net.qrxa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.EmailBlacklistMapper;
import net.qrxa.model.dto.EmailBlacklistDto;
import net.qrxa.model.entity.EmailBlacklist;
import net.qrxa.model.entity.EmailRecord;
import net.qrxa.model.enums.BlacklistTypeEnum;
import net.qrxa.model.request.AddBlacklistRequest;
import net.qrxa.model.request.BatchBlacklistRequest;
import net.qrxa.model.request.BlacklistQueryRequest;
import net.qrxa.model.request.EmailTimeRangeRequest;
import net.qrxa.service.EmailBlacklistService;
import net.qrxa.service.EmailRecordService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import cn.hutool.core.util.StrUtil;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 邮件黑名单服务实现类
 * 实现黑名单的增删改查等功能
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailBlacklistServiceImpl extends BaseServiceImpl<EmailBlacklistMapper, EmailBlacklist> implements EmailBlacklistService {

    private final EmailRecordService emailRecordService;

    @Override
    public void addBlacklist(AddBlacklistRequest request) {
        ServiceAssert.notNull(request, "请求参数不能为空");
        ServiceAssert.notNull(request.getType(), "黑名单类型不能为空");
        ServiceAssert.hasText(request.getValue(), "黑名单值不能为空");

        EmailBlacklist blacklist = new EmailBlacklist();
        blacklist.setType(request.getType().getCode());
        blacklist.setValue(request.getValue());
        blacklist.setExpireTime(request.getExpireTime());
        blacklist.setBlockTime(new Date());

        boolean save = save(blacklist);
        ServiceAssert.state(save, "添加黑名单记录失败");
    }

    @Override
    public void removeBlacklist(BlacklistQueryRequest request) {
        ServiceAssert.notNull(request, "请求参数不能为空");
        ServiceAssert.notNull(request.getType(), "黑名单类型不能为空");
        ServiceAssert.hasText(request.getValue(), "黑名单值不能为空");

        boolean remove = remove(lambdaQuery()
                .eq(EmailBlacklist::getType, request.getType().getCode())
                .eq(EmailBlacklist::getValue, request.getValue()));
        ServiceAssert.state(remove, "移除黑名单记录失败");
    }

    /**
     * 检查是否在黑名单中
     * 如果过期时间为null，表示永久封禁
     * 如果过期时间大于当前时间，表示仍在封禁期内
     *
     * @param type 黑名单类型（EMAIL/DOMAIN/IP）
     * @param value 要检查的值（邮箱地址、域名或IP）
     * @return true表示在黑名单中，false表示不在
     */
    @Override
    public boolean isBlacklisted(BlacklistTypeEnum type, String value) {
        ServiceAssert.notNull(type, "黑名单类型不能为空");
        ServiceAssert.hasText(value, "黑名单值不能为空");

        // 创建查询条件
        LambdaQueryWrapper<EmailBlacklist> queryWrapper = Wrappers.lambdaQuery(EmailBlacklist.class)
                .eq(EmailBlacklist::getType, type.getCode())
                .eq(EmailBlacklist::getValue, value)
                .and(wrapper -> wrapper
                        // 过期时间为null（永久封禁）
                        .isNull(EmailBlacklist::getExpireTime)
                        // 或者过期时间大于当前时间（仍在封禁期内）
                        .or()
                        .gt(EmailBlacklist::getExpireTime, new Date())
                );

        return super.isExist(queryWrapper);
    }


    /**
     * 分页查询黑名单记录
     *
     * @param page 分页参数
     * @param dto 查询条件，包含黑名单类型、值、原因和时间范围等
     * @return 分页结果
     */
    @Override
    public Page<EmailBlacklist> page(Page<EmailBlacklist> page, EmailBlacklistDto dto) {
        // 参数校验
        ServiceAssert.notNull(page, "分页参数不能为空");

        // 创建查询条件构造器
        LambdaQueryWrapper<EmailBlacklist> queryWrapper = Wrappers.lambdaQuery(EmailBlacklist.class);

        // 添加查询条件，使用条件构造器的链式调用方式
        if (Objects.nonNull(dto)) {
            // 基本查询条件：类型、值、原因
            if (Objects.nonNull(dto.getType())) {
                queryWrapper.eq(EmailBlacklist::getType, dto.getType().getCode());
            }
            queryWrapper.like(StrUtil.isNotBlank(dto.getValue()),
                            EmailBlacklist::getValue, dto.getValue())
                    .like(StrUtil.isNotBlank(dto.getReason()),
                            EmailBlacklist::getReason, dto.getReason());

            // 添加封禁时间范围查询条件
            queryWrapper.ge(Objects.nonNull(dto.getStartBlockTime()),
                            EmailBlacklist::getBlockTime, dto.getStartBlockTime())
                    .le(Objects.nonNull(dto.getEndBlockTime()),
                            EmailBlacklist::getBlockTime, dto.getEndBlockTime());

            // 添加过期时间范围查询条件
            queryWrapper.ge(Objects.nonNull(dto.getStartExpireTime()),
                            EmailBlacklist::getExpireTime, dto.getStartExpireTime())
                    .le(Objects.nonNull(dto.getEndExpireTime()),
                            EmailBlacklist::getExpireTime, dto.getEndExpireTime());
        }

        // 按创建时间降序排序
        queryWrapper.orderByDesc(EmailBlacklist::getCreateTime);

        // 执行分页查询并返回结果
        return page(page, queryWrapper);
    }

    /**
     * 异步执行自动封禁检查
     * 根据失败记录和阈值自动将符合条件的邮箱加入黑名单
     *
     * @param failureThreshold 失败阈值
     */
    @Override
    @Async
    public void executeAutoBlockCheckAsync(Integer failureThreshold) {
        log.info("开始执行异步自动封禁检查任务, 失败阈值: {}", failureThreshold);

        try {
            ServiceAssert.notNull(failureThreshold, "失败阈值不能为空");
            ServiceAssert.isTrue(failureThreshold > 0, "失败阈值必须大于0");

            // 获取检查时间范围（默认过去24小时）
            Date startTime = new Date(System.currentTimeMillis() - SystemConstants.Time.DEFAULT_AUTO_BLOCK_CHECK_RANGE_MILLIS);
            Date endTime = new Date();

            // 构建查询请求
            EmailTimeRangeRequest timeRangeRequest = new EmailTimeRangeRequest();
            timeRangeRequest.setStartTime(startTime);
            timeRangeRequest.setEndTime(endTime);

            // 获取时间范围内的发送记录
            List<EmailRecord> failedRecords = emailRecordService.getRecordsByTimeRange(timeRangeRequest);
            log.debug("获取到 {} 条发送记录进行检查", failedRecords.size());

            // 使用AtomicInteger实现线程安全计数
            final AtomicInteger blockedCount = new AtomicInteger(0);

            // 按邮箱分组并统计失败次数
            failedRecords.stream()
                .filter(record -> !record.getStatus())  // 只处理失败记录
                .collect(Collectors.groupingBy(EmailRecord::getEmail))
                .forEach((email, records) -> {
                    // 如果失败次数超过阈值，加入黑名单
                    if (records.size() >= failureThreshold) {
                        log.info("邮箱 {} 在检查时间范围内失败次数({})超过阈值({}), 执行自动封禁",
                                email, records.size(), failureThreshold);

                        // 先检查是否已在黑名单中
                        if (!isBlacklisted(BlacklistTypeEnum.EMAIL, email)) {
                            try {
                                // 构建添加黑名单请求
                                AddBlacklistRequest addRequest = new AddBlacklistRequest();
                                addRequest.setType(BlacklistTypeEnum.EMAIL);
                                addRequest.setValue(email);
                                addRequest.setReason("自动封禁：24小时内发送失败次数超过阈值");
                                addRequest.setExpireTime(new Date(System.currentTimeMillis() +
                                        SystemConstants.Time.DEFAULT_BLACKLIST_EXPIRE_MILLIS));

                                // 添加到黑名单
                                addBlacklist(addRequest);
                                blockedCount.incrementAndGet();
                                log.info("邮箱 {} 已成功添加到黑名单，过期时间: {}", email, addRequest.getExpireTime());
                            } catch (Exception e) {
                                log.error("自动封禁邮箱 {} 失败: {}", email, e.getMessage(), e);
                            }
                        } else {
                            log.debug("邮箱 {} 已在黑名单中，跳过封禁", email);
                        }
                    }
                });

            log.info("自动封禁检查完成，共封禁 {} 个邮箱", blockedCount.get());
        } catch (Exception e) {
            log.error("异步自动封禁检查任务执行异常: {}", e.getMessage(), e);
            throw new ServiceException("自动封禁检查失败", e);
        }
    }
}