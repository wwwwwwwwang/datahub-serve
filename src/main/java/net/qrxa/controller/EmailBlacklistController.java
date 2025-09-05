package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.dto.EmailBlacklistDto;
import net.qrxa.model.entity.EmailBlacklist;
import net.qrxa.model.enums.BlacklistTypeEnum;
import net.qrxa.model.request.AddBlacklistRequest;
import net.qrxa.model.request.BatchBlacklistRequest;
import net.qrxa.model.request.BlacklistQueryRequest;
import net.qrxa.service.EmailBlacklistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/email/blacklist")
@RequiredArgsConstructor
@Tag(name = "邮件黑名单", description = "邮件黑名单管理接口")
public class EmailBlacklistController extends BaseController {

    private final EmailBlacklistService emailBlacklistService;

    @Operation(summary = "添加黑名单记录")
    @PostMapping("/add")
    public Result<Void> addBlacklist(@Validated @RequestBody AddBlacklistRequest request) {
        emailBlacklistService.addBlacklist(request);
        log.info("添加黑名单记录: type={}, value={}, reason={}", request.getType(), request.getValue(), request.getReason());
        return Result.buildSuccess();
    }

    @Operation(summary = "移除黑名单记录")
    @DeleteMapping("/remove")
    public Result<Void> removeBlacklist(@Validated @RequestBody BlacklistQueryRequest request) {
        emailBlacklistService.removeBlacklist(request);
        log.info("移除黑名单记录: type={}, value={}", request.getType(), request.getValue());
        return Result.buildSuccess();
    }


    @Operation(summary = "分页查询黑名单记录")
    @GetMapping("/page")
    public Result<Page<EmailBlacklist>> page(
            @Parameter(description = "分页参数") Page<EmailBlacklist> page,
            @Parameter(description = "查询条件") @Validated EmailBlacklistDto dto) {
        // 执行分页查询
        Page<EmailBlacklist> result = emailBlacklistService.page(page, dto);
        return Result.buildSuccess(result);
    }

}