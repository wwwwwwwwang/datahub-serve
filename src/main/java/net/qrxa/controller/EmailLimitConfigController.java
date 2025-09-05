package net.qrxa.controller;

import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.dto.EmailLimitDto;
import net.qrxa.model.entity.EmailLimit;
import net.qrxa.service.EmailLimitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 邮件限制配置控制器
 * 负责邮件发送频率限制、自动封禁等配置管理
 * 黑名单具体管理功能请使用 EmailBlacklistController
 */
@Slf4j
@RestController
@RequestMapping("/email/limit")
@RequiredArgsConstructor
@Tag(name = "邮件限制配置", description = "邮件发送频率限制和自动封禁配置管理接口")
public class EmailLimitConfigController extends BaseController {

    private final EmailLimitService emailLimitService;

    @Operation(summary = "获取当前邮件发送限制配置")
    @GetMapping("/config")
    public Result<EmailLimit> getEmailLimitConfig() {
        return success(emailLimitService.getEmailLimitConfig());
    }

    @Operation(summary = "更新邮件限制配置")
    @PutMapping("/config")
    public Result<Void> updateEmailLimitConfig(@Validated @RequestBody EmailLimitDto dto) {
        emailLimitService.updateEmailLimitConfig(dto);
        log.info("更新邮件限制配置: {}", dto);
        return success();
    }


}