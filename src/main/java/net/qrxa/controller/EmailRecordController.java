package net.qrxa.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.dto.EmailRecordDto;
import net.qrxa.model.entity.EmailRecord;
import net.qrxa.service.EmailRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/email/record")
@RequiredArgsConstructor
@Tag(name = "邮件记录", description = "邮件发送记录管理接口")
public class EmailRecordController extends BaseController {

    private final EmailRecordService emailRecordService;

    @Operation(summary = "分页查询邮件发送记录")
    @GetMapping("/page")
    public Result<Page<EmailRecord>> page(
            @Parameter(description = "分页参数") Page<EmailRecord> page,
            @Parameter(description = "查询条件") @Validated EmailRecordDto dto) {
        // 使用Result类的正确泛型方法
        Page<EmailRecord> result = emailRecordService.page(page, dto);
        return Result.buildSuccess(result);
    }
}