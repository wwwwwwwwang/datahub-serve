package net.qrxa.framework.common.openai.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @ClassName entity
 * @Desc
 * @Author wangjian
 * @Date 2025/9/11 18:26
 * @Version 1.0
 **/
@Data
@Schema(description = "聊天内容")
public class Message {

    /**
     * 系统提示词
     */
    @Schema(description = "系统提示词")
    private String systemPrompt;

    /**
     * 图片提示词
     */
    @Schema(description = "图片提示词")
    private String imagePrompt;

    /**
     * 图片地址
     */
    @Schema(description = "图片地址")
    private String imageUrl;
}
