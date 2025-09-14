package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.UserFeedback;
import net.qrxa.model.request.UserFeedbackCreateRequest;
import net.qrxa.model.request.UserFeedbackModifyRequest;
import net.qrxa.model.request.UserFeedbackPageRequest;
import net.qrxa.model.request.UserFeedbackStatusUpdateRequest;
import net.qrxa.service.UserFeedbackService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户反馈管理控制器
 * 提供用户反馈相关的接口
 * 包括反馈的CRUD操作和状态管理
 *
 * @date 2024/01/01
 */
@Tag(name = "用户反馈管理", description = "提供用户反馈管理相关接口")
@RestController
@RequestMapping("/feedback")
@RequiredArgsConstructor
public class UserFeedbackController extends BaseController {

    private final UserFeedbackService userFeedbackService;

    /**
     * 创建用户反馈
     */
    @Operation(summary = "创建用户反馈", description = "用户提交反馈信息")
    @PostMapping("/create")
    @Log(title = "创建用户反馈")
    public Result<Void> create(
            @Parameter(description = "反馈创建请求") @Validated @RequestBody UserFeedbackCreateRequest createRequest) {
        Long userId = SecurityUtils.getCurrentUserId();
        userFeedbackService.createFeedback(createRequest, userId);
        return success("反馈提交成功");
    }

    /**
     * 修改用户反馈
     */
    @Operation(summary = "修改用户反馈", description = "修改反馈信息")
    @PutMapping("/modify")
    @Log(title = "修改用户反馈")
    public Result<Void> modify(
            @Parameter(description = "反馈修改请求") @Validated @RequestBody UserFeedbackModifyRequest modifyRequest) {
        userFeedbackService.modifyFeedback(modifyRequest);
        return success("反馈修改成功");
    }

    /**
     * 获取反馈详情
     */
    @Operation(summary = "获取反馈详情", description = "根据反馈ID获取详细信息")
    @GetMapping("/detail/{id}")
    public Result<UserFeedback> detail(
            @Parameter(description = "反馈ID") @PathVariable Long id) {
        UserFeedback feedback = userFeedbackService.getFeedbackById(id);
        return success(feedback);
    }

    /**
     * 分页查询反馈列表
     */
    @Operation(summary = "分页查询反馈列表", description = "支持多条件查询反馈列表")
    @GetMapping("/page")
    public Result<Page<UserFeedback>> page(
            @Parameter(description = "分页参数") Page<UserFeedback> page,
            @Parameter(description = "查询条件") UserFeedbackPageRequest pageRequest) {
        Page<UserFeedback> result = userFeedbackService.pageFeedbacks(page, pageRequest);
        return success(result);
    }

    /**
     * 删除反馈
     */
    @Operation(summary = "删除反馈", description = "根据反馈ID删除反馈")
    @DeleteMapping("/remove/{id}")
    @Log(title = "删除反馈")
    public Result<Void> remove(
            @Parameter(description = "反馈ID") @PathVariable Long id) {
        userFeedbackService.removeFeedback(id);
        return success("反馈删除成功");
    }

    /**
     * 更新反馈状态
     */
    @Operation(summary = "更新反馈状态", description = "管理员处理反馈，更新状态和回复")
    @PutMapping("/status")
    @Log(title = "更新反馈状态")
    public Result<Void> updateStatus(
            @Parameter(description = "反馈状态更新请求") @Validated @RequestBody UserFeedbackStatusUpdateRequest request) {
        userFeedbackService.updateFeedbackStatus(request);
        return success(String.format("反馈%s成功", request.getStatus().getDesc()));
    }
}
