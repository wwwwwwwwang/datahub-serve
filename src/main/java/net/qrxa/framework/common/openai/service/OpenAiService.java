package net.qrxa.framework.common.openai.service;

import net.qrxa.framework.common.openai.entity.Message;

/**
 * @ClassName ChatService
 * @Desc
 * @Author wangjian
 * @Date 2025/9/11 17:50
 * @Version 1.0
 **/
public interface OpenAiService {

    /**
     * 与大模型对话
     * @param message
     * @return
     */
    String chat(Message message);
}
