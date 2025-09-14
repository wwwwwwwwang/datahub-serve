package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.UserFeedback;
import net.qrxa.model.request.UserFeedbackCreateRequest;
import net.qrxa.model.request.UserFeedbackModifyRequest;
import net.qrxa.model.request.UserFeedbackPageRequest;
import net.qrxa.model.request.UserFeedbackStatusUpdateRequest;

/**
 * 用户反馈服务接口
 * 提供用户反馈管理相关的业务操作
 * 包括反馈的CRUD、状态更新等功能
 *
 * @author DataHub Team
 * @date 2024/01/01
 */
public interface UserFeedbackService extends BaseService<UserFeedback> {

    /**
     * 创建用户反馈
     * 用户提交反馈信息，系统自动设置初始状态为待处理
     * 包括基本信息保存和状态初始化
     *
     * @param createRequest 反馈创建请求，包含反馈类型、内容、联系方式
     * @param userId        当前用户ID，从安全上下文获取
     * @throws net.qrxa.framework.common.exception.base.ServiceException 当参数验证失败时抛出
     */
    void createFeedback(UserFeedbackCreateRequest createRequest, Long userId);

    /**
     * 修改用户反馈
     * 更新反馈的基本信息，包括类型、内容、联系方式等
     * 只有反馈的创建者或管理员可以修改
     *
     * @param modifyRequest 反馈修改请求，包含反馈ID和要修改的字段
     * @throws net.qrxa.framework.common.exception.base.ServiceException 当反馈不存在或权限不足时抛出
     */
    void modifyFeedback(UserFeedbackModifyRequest modifyRequest);

    /**
     * 分页查询用户反馈列表
     * 支持多条件查询，包括用户ID、反馈类型、处理状态、内容关键词等
     * 按创建时间倒序排列
     *
     * @param page        分页对象，包含页码、页大小等分页参数
     * @param pageRequest 查询条件，支持多维度筛选
     * @return 分页结果，包含反馈列表和分页信息
     */
    Page<UserFeedback> pageFeedbacks(Page<UserFeedback> page, UserFeedbackPageRequest pageRequest);

    /**
     * 获取用户反馈详情
     * 根据反馈ID获取完整的反馈信息
     * 包含反馈基本信息和处理信息
     *
     * @param id 反馈ID
     * @return 反馈详情对象
     * @throws net.qrxa.framework.common.exception.base.ServiceException 当反馈不存在时抛出
     */
    UserFeedback getFeedbackById(Long id);

    /**
     * 删除用户反馈
     * 执行软删除操作，设置deleted字段为true
     * 只有反馈的创建者或管理员可以删除
     *
     * @param id 反馈ID
     * @throws net.qrxa.framework.common.exception.base.ServiceException 当反馈不存在或权限不足时抛出
     */
    void removeFeedback(Long id);

    /**
     * 处理反馈
     * 管理员处理用户反馈，设置处理状态并添加处理回复
     * 业务规则：
     * 1. 只有待处理状态的反馈才能被处理
     * 2. 处理时状态只能设置为已解决或已忽略
     * 支持状态流转：待处理 -> 已解决/已忽略
     *
     * @param request 反馈处理请求，包含反馈ID、处理结果状态(RESOLVED/IGNORED)和管理员回复
     * @throws net.qrxa.framework.common.exception.base.ServiceException 当反馈不存在、状态不允许处理或传入状态无效时抛出
     */
    void processFeedback(UserFeedbackStatusUpdateRequest request);
}
