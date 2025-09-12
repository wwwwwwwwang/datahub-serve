package net.qrxa.framework.common.openai.service.impl;

import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionContentPart;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.service.ArkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.openai.entity.Message;
import net.qrxa.framework.common.openai.properties.OpenAiProperties;
import net.qrxa.framework.common.openai.service.OpenAiService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @ClassName DouBaoOpenAiServiceImpl
 * @Desc
 * @Author wangjian
 * @Date 2025/9/11 17:54
 * @Version 1.0
 **/
@Slf4j
@RequiredArgsConstructor
public class DouBaoOpenAiServiceImpl implements OpenAiService {

    private final OpenAiProperties properties;

    /**
     * 与大模型对话
     * @param message 用户输入
     * @return 大模型返回的文本
     */
    @Override
    public String chat(Message message) {
        // 创建ArkService实例
        ArkService arkService = ArkService.builder().apiKey(properties.getApiKey()).build();

        try {
            // 初始化消息列表
            List<ChatMessage> chatMessages = new ArrayList<>();

            // 添加系统提示词
            ChatMessage systemMessage = ChatMessage.builder()
                    .role(ChatMessageRole.SYSTEM)  // 系统角色
                    .content(properties.getSystemPrompt()) // 提示词内容
                    .build();
            chatMessages.add(systemMessage);

            // 图片信息 希望模型理解的图片
            List<ChatCompletionContentPart> multiContent = new ArrayList<>();
            ChatCompletionContentPart imageUrl = ChatCompletionContentPart.builder()
                    .type("image_url")
                    .imageUrl(new ChatCompletionContentPart.ChatCompletionContentPartImageURL(message.getImageUrl(), "high"))
                    .build();
            // 文本消息 希望模型根据图片信息回答的问题
            ChatCompletionContentPart text = ChatCompletionContentPart.builder()
                    .type("text")
                    .text(properties.getImagePrompt().replace("{parasite}", message.getContent()))
                    .build();


            multiContent.addAll(Arrays.asList(imageUrl,text));
            // 创建用户消息
            ChatMessage userMessage = ChatMessage.builder()
                    .role(ChatMessageRole.USER)
                    .multiContent(multiContent)
                    .build();
            chatMessages.add(userMessage);

            // 创建聊天完成请求
            ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                    .model(properties.getModelId())
                    .messages(chatMessages)
                    .thinking(new ChatCompletionRequest.ChatCompletionRequestThinking(properties.getThinking()))
                    .build();

            // 发送请求并获取响应
            StringBuilder result = new StringBuilder();
            arkService.createChatCompletion(chatCompletionRequest)
                    .getChoices()
                    .forEach(choice -> result.append(choice.getMessage().getContent()));

            return result.toString();

        } catch (Exception e) {
            // 可以返回错误信息或者抛出自定义异常
            e.printStackTrace();
            return "请求失败: " + e.getMessage();
        } finally {
            arkService.shutdownExecutor();
        }
    }
}
