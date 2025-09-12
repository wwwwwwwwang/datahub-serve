package net.qrxa.controller;

import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.service.ArkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.common.openai.entity.Message;
import net.qrxa.framework.common.openai.service.OpenAiService;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.dto.DetectRequest;
import net.qrxa.model.enums.BusinessType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName ChatController
 * @Desc
 * @Author wangjian
 * @Date 2025/9/8 13:57
 * @Version 1.0
 **/
@Tag(name = "大模型调用", description = "提供大模型调用等相关接口")
@Slf4j
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final OpenAiService openAiService;
    private final StorageProperties storageProperties;

    @Log(title = "与大模型对话", businessType = BusinessType.OTHER)
    @Operation(summary = "与大模型对话")
    @PostMapping
    public Result<String> detect(@RequestBody Message message) {
        message.setImageUrl(storageProperties.getFileUrl(message.getImageUrl()));
        return Result.buildSuccess(openAiService.chat(message));
    }
}
