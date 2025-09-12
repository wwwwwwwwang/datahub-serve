package net.qrxa.framework.common.openai.service.impl;

import cn.hutool.json.JSON;
import cn.hutool.json.JSONUtil;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionContentPart;
import com.volcengine.ark.runtime.model.completion.chat.ChatCompletionRequest;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessage;
import com.volcengine.ark.runtime.model.completion.chat.ChatMessageRole;
import com.volcengine.ark.runtime.service.ArkService;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.openai.entity.Message;
import net.qrxa.framework.common.openai.properties.OpenAiProperties;
import net.qrxa.framework.common.openai.service.OpenAiService;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 豆包大模型OpenAI服务实现类
 *
 * @author wangjian
 * @version 1.0
 * @since 2025/9/11
 */
@Slf4j
@Service
public class DouBaoOpenAiServiceImpl implements OpenAiService {

    private final OpenAiProperties properties;
    private ArkService arkService;
    private ConnectionPool connectionPool;
    private Dispatcher dispatcher;

    public DouBaoOpenAiServiceImpl(OpenAiProperties properties) {
        this.properties = properties;
    }

    /**
     * 初始化ArkService连接
     */
    @PostConstruct
    private void initializeArkService() {
        try {
            // 初始化连接池
            this.connectionPool = new ConnectionPool(
                    properties.getConnectionPool().getMaxIdleConnections(),
                    properties.getConnectionPool().getKeepAliveDuration(),
                    TimeUnit.SECONDS
            );

            // 初始化调度器并配置参数
            this.dispatcher = new Dispatcher();

            // 根据业务需求配置调度器参数
            int maxRequests = properties.getDispatcher() != null && properties.getDispatcher().getMaxRequests() > 0
                    ? properties.getDispatcher().getMaxRequests()
                    : 64; // 默认全局最大64个并发请求

            int maxRequestsPerHost = properties.getDispatcher() != null && properties.getDispatcher().getMaxRequestsPerHost() > 0
                    ? properties.getDispatcher().getMaxRequestsPerHost()
                    : 5;  // 默认每个主机最大5个并发请求

            this.dispatcher.setMaxRequests(maxRequests);
            this.dispatcher.setMaxRequestsPerHost(maxRequestsPerHost);

            // 构建ArkService
            this.arkService = ArkService.builder()
                    .dispatcher(dispatcher)
                    .connectionPool(connectionPool)
                    .apiKey(properties.getApiKey())
                    .build();

            log.info("豆包大模型服务初始化成功");
        } catch (Exception e) {
            log.error("豆包大模型服务初始化失败", e);
            throw new ServiceException("豆包大模型服务初始化失败", e);
        }
    }

    /**
     * 与大模型对话
     *
     * @param message 用户输入消息
     * @return 大模型返回的文本
     * @throws IllegalArgumentException 当参数无效时抛出
     * @throws RuntimeException 当调用失败时抛出
     */
    @Override
    public String chat(Message message) {
        // 参数校验
        validateMessage(message);

        try {
            // 构建聊天消息列表
            List<ChatMessage> chatMessages = buildChatMessages(message);

            // 创建聊天完成请求
            ChatCompletionRequest request = ChatCompletionRequest.builder()
                    .model(properties.getModelId())
                    .messages(chatMessages)
                    .thinking(new ChatCompletionRequest.ChatCompletionRequestThinking(properties.getThinking()))
                    .build();
            log.info("豆包大模型请求 - 模型: {}, 消息数量: {}, 用户输入: {}",
                    properties.getModelId(), chatMessages.size(), JSONUtil.toJsonStr(chatMessages));
            // 发送请求并获取响应
            StringBuilder result = new StringBuilder();
            arkService.createChatCompletion(request)
                    .getChoices()
                    .forEach(choice -> {
                        Object contentObj = choice.getMessage().getContent();
                        if (contentObj != null) {
                            String content = contentObj.toString();
                            if (StringUtils.hasText(content)) {
                                result.append(content);
                            }
                        }
                    });

            String response = result.toString();
            log.info("豆包大模型响应 - 响应长度: {}, 响应内容: {}",
                    response.length(), response);
            return StringUtils.hasText(response) ? response : "模型未返回有效响应";

        } catch (Exception e) {
            log.error("豆包大模型调用失败，错误信息: {}", e.getMessage(), e);
            throw new ServiceException("豆包大模型调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 验证消息参数
     *
     * @param message 待验证的消息
     */
    private void validateMessage(Message message) {
        if (message == null) {
            throw new ServiceException("消息不能为空");
        }

        if (!StringUtils.hasText(message.getContent())) {
            throw new ServiceException("消息内容不能为空");
        }

        // 如果有图片URL，验证其有效性
        if (StringUtils.hasText(message.getImageUrl()) && !isValidImageUrl(message.getImageUrl())) {
            throw new ServiceException("图片URL格式无效");
        }
    }

    /**
     * 验证图片URL格式
     *
     * @param imageUrl 图片URL
     * @return 是否有效
     */
    private boolean isValidImageUrl(String imageUrl) {
        // 简单的URL格式验证
        return imageUrl.toLowerCase().startsWith("http://") ||
                imageUrl.toLowerCase().startsWith("https://") ||
                imageUrl.toLowerCase().startsWith("data:image/");
    }

    /**
     * 构建聊天消息列表
     *
     * @param message 用户消息
     * @return 聊天消息列表
     */
    private List<ChatMessage> buildChatMessages(Message message) {
        List<ChatMessage> chatMessages = new ArrayList<>();

        // 添加系统提示词
        if (StringUtils.hasText(properties.getSystemPrompt())) {
            ChatMessage systemMessage = ChatMessage.builder()
                    .role(ChatMessageRole.SYSTEM)
                    .content(properties.getSystemPrompt())
                    .build();
            chatMessages.add(systemMessage);
        }

        // 构建用户消息
        ChatMessage userMessage = buildUserMessage(message);
        chatMessages.add(userMessage);

        return chatMessages;
    }

    /**
     * 构建用户消息
     *
     * @param message 用户输入
     * @return 用户聊天消息
     */
    private ChatMessage buildUserMessage(Message message) {
        // 如果有图片，构建多模态消息
        if (StringUtils.hasText(message.getImageUrl())) {
            return buildMultiModalMessage(message);
        } else {
            // 纯文本消息
            return ChatMessage.builder()
                    .role(ChatMessageRole.USER)
                    .content(message.getContent())
                    .build();
        }
    }

    /**
     * 构建多模态消息（图片+文本）
     *
     * @param message 包含图片的消息
     * @return 多模态聊天消息
     */
    private ChatMessage buildMultiModalMessage(Message message) {
        List<ChatCompletionContentPart> multiContent = new ArrayList<>();

        // 添加图片内容
        ChatCompletionContentPart imageContent = ChatCompletionContentPart.builder()
                .type("image_url")
                .imageUrl(new ChatCompletionContentPart.ChatCompletionContentPartImageURL(
                        message.getImageUrl(), "high"))
                .build();
        multiContent.add(imageContent);

        // 添加文本内容
        String textContent = StringUtils.hasText(properties.getImagePrompt()) ?
                properties.getImagePrompt().replace("{parasite}", message.getContent()) :
                message.getContent();

        ChatCompletionContentPart textPart = ChatCompletionContentPart.builder()
                .type("text")
                .text(textContent)
                .build();
        multiContent.add(textPart);

        return ChatMessage.builder()
                .role(ChatMessageRole.USER)
                .multiContent(multiContent)
                .build();
    }

    /**
     * 销毁资源
     */
    @PreDestroy
    public void destroy() {
        try {
            if (arkService != null) {
                arkService.shutdownExecutor();
                log.info("豆包大模型服务资源释放成功");
            }
        } catch (Exception e) {
            log.warn("销毁豆包大模型服务时出现警告", e);
        }
    }
}