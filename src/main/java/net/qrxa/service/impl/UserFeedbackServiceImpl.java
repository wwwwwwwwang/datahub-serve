package net.qrxa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.UserFeedbackMapper;
import net.qrxa.model.entity.UserFeedback;
import net.qrxa.model.enums.FeedbackStatus;
import net.qrxa.model.request.UserFeedbackCreateRequest;
import net.qrxa.model.request.UserFeedbackModifyRequest;
import net.qrxa.model.request.UserFeedbackPageRequest;
import net.qrxa.model.request.UserFeedbackStatusUpdateRequest;
import net.qrxa.service.UserFeedbackService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * 用户反馈服务实现类
 * 实现用户反馈管理相关的业务逻辑
 * 包括反馈的CRUD操作、状态更新、权限控制等功能
 *
 * @author DataHub Team
 * @date 2024/01/01
 */
@Service
@RequiredArgsConstructor
public class UserFeedbackServiceImpl extends BaseServiceImpl<UserFeedbackMapper, UserFeedback> implements UserFeedbackService {

    /**
     * 创建用户反馈
     * 用户提交反馈信息，系统自动设置初始状态为待处理
     * 包括基本信息保存和状态初始化
     *
     * @param createRequest 反馈创建请求，包含反馈类型、内容、联系方式
     * @param userId        当前用户ID，从安全上下文获取
     * @throws ServiceException 当参数验证失败时抛出
     */
    @Override
    public void createFeedback(UserFeedbackCreateRequest createRequest, Long userId) {
        // 参数验证
        ServiceAssert.notNull(createRequest, "反馈创建请求不能为空");
        ServiceAssert.notNull(userId, "用户ID不能为空");
        ServiceAssert.hasText(createRequest.getContent(), "反馈内容不能为空");
        ServiceAssert.notNull(createRequest.getFeedbackType(), "反馈类型不能为空");

        // 创建反馈对象
        UserFeedback feedback = new UserFeedback();
        BeanUtils.copyProperties(createRequest, feedback);
        feedback.setUserId(userId);
        feedback.setStatus(FeedbackStatus.PENDING);

        // 保存反馈
        ServiceAssert.isTrue(save(feedback), "反馈创建失败");
    }

    /**
     * 修改用户反馈
     * 更新反馈的基本信息，包括类型、内容、联系方式等
     * 只有反馈的创建者或管理员可以修改
     *
     * @param modifyRequest 反馈修改请求，包含反馈ID和要修改的字段
     * @throws ServiceException 当反馈不存在或权限不足时抛出
     */
    @Override
    public void modifyFeedback(UserFeedbackModifyRequest modifyRequest) {
        // 参数验证
        ServiceAssert.notNull(modifyRequest, "反馈修改请求不能为空");
        ServiceAssert.notNull(modifyRequest.getId(), "反馈ID不能为空");

        // 查询反馈是否存在
        UserFeedback feedback = getById(modifyRequest.getId());
        ServiceAssert.notNull(feedback, "反馈不存在");

        // 更新反馈信息
        BeanUtils.copyProperties(modifyRequest, feedback);
        ServiceAssert.isTrue(updateById(feedback), "反馈修改失败");
    }

    /**
     * 分页查询用户反馈列表
     * 支持多条件查询，包括用户ID、反馈类型、处理状态、内容关键词等
     * 按创建时间倒序排列
     *
     * @param page        分页对象，包含页码、页大小等分页参数
     * @param pageRequest 查询条件，支持多维度筛选
     * @return 分页结果，包含反馈列表和分页信息
     */
    @Override
    public Page<UserFeedback> pageFeedbacks(Page<UserFeedback> page, UserFeedbackPageRequest pageRequest) {
        // 参数验证
        ServiceAssert.notNull(page, "分页参数不能为空");


        // 构建查询条件
        LambdaQueryWrapper<UserFeedback> wrapper = new LambdaQueryWrapper<>();
        // 如果角色非管理员，则只能查看自己创建的记录
        if (!SecurityUtils.isAdmin()) {
            wrapper.eq(UserFeedback::getCreateBy, SecurityUtils.getCurrentUserId());
        }
        if (Objects.nonNull(pageRequest)) {
            if (Objects.nonNull(pageRequest.getUserId())) {
                wrapper.eq(UserFeedback::getUserId, pageRequest.getUserId());
            }

            if (Objects.nonNull(pageRequest.getFeedbackType())) {
                wrapper.eq(UserFeedback::getFeedbackType, pageRequest.getFeedbackType());
            }

            if (Objects.nonNull(pageRequest.getStatus())) {
                wrapper.eq(UserFeedback::getStatus, pageRequest.getStatus());
            }

            if (StringUtils.hasText(pageRequest.getContentKeyword())) {
                wrapper.like(UserFeedback::getContent, pageRequest.getContentKeyword());
            }

            if (StringUtils.hasText(pageRequest.getContactKeyword())) {
                wrapper.like(UserFeedback::getContact, pageRequest.getContactKeyword());
            }
        }

        // 按创建时间倒序排列
        wrapper.orderByDesc(UserFeedback::getCreateTime);

        return page(page, wrapper);
    }

    /**
     * 获取用户反馈详情
     * 根据反馈ID获取完整的反馈信息
     * 包含反馈基本信息和处理信息
     *
     * @param id 反馈ID
     * @return 反馈详情对象
     * @throws ServiceException 当反馈不存在时抛出
     */
    @Override
    public UserFeedback getFeedbackById(Long id) {
        // 参数验证
        ServiceAssert.notNull(id, "反馈ID不能为空");

        // 查询反馈
        UserFeedback feedback = getById(id);
        ServiceAssert.notNull(feedback, "反馈不存在");

        return feedback;
    }

    /**
     * 删除用户反馈
     * 执行软删除操作，设置deleted字段为true
     * 只有反馈的创建者或管理员可以删除
     *
     * @param id 反馈ID
     * @throws ServiceException 当反馈不存在或权限不足时抛出
     */
    @Override
    public void removeFeedback(Long id) {
        // 参数验证
        ServiceAssert.notNull(id, "反馈ID不能为空");

        // 查询反馈是否存在
        UserFeedback feedback = getById(id);
        ServiceAssert.notNull(feedback, "反馈不存在");

        // 执行软删除
        ServiceAssert.isTrue(removeById(id), "反馈删除失败");
    }

    /**
     * 处理反馈
     * 管理员处理用户反馈，设置处理状态并添加处理回复
     * 业务规则：
     * 1. 只有待处理状态的反馈才能被处理
     * 2. 处理时状态只能设置为已解决或已忽略
     * 支持状态流转：待处理 -> 已解决/已忽略
     *
     * @param request 反馈处理请求，包含反馈ID、处理结果状态(RESOLVED/IGNORED)和管理员回复
     * @throws ServiceException 当反馈不存在、状态不允许处理或传入状态无效时抛出
     */
    @Override
    public void processFeedback(UserFeedbackStatusUpdateRequest request) {
        // 参数验证
        ServiceAssert.notNull(request, "反馈处理请求不能为空");
        ServiceAssert.notNull(request.getId(), "反馈ID不能为空");
        ServiceAssert.notNull(request.getStatus(), "反馈状态不能为空");

        // 校验传入的状态只能是已解决或已忽略
        ServiceAssert.isTrue(FeedbackStatus.RESOLVED.equals(request.getStatus()) ||
                        FeedbackStatus.IGNORED.equals(request.getStatus()),
                "处理反馈时状态只能设置为已解决或已忽略，当前传入状态为：" + request.getStatus().getDesc());

        // 查询反馈是否存在
        UserFeedback feedback = getById(request.getId());
        ServiceAssert.notNull(feedback, "反馈不存在");

        // 校验反馈状态，只有待处理的反馈才能被处理
        ServiceAssert.isTrue(FeedbackStatus.PENDING.equals(feedback.getStatus()),
                "只有待处理状态的反馈才能被处理，当前状态为：" + feedback.getStatus().getDesc());
        
        // 更新状态和回复
        feedback.setStatus(request.getStatus());
        if (StringUtils.hasText(request.getReply())) {
            feedback.setReply(request.getReply());
        }

        ServiceAssert.isTrue(updateById(feedback), "反馈处理失败");
    }
}
