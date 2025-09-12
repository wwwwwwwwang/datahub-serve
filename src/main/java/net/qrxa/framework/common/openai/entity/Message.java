package net.qrxa.framework.common.openai.entity;

import lombok.Data;

/**
 * @ClassName entity
 * @Desc
 * @Author wangjian
 * @Date 2025/9/11 18:26
 * @Version 1.0
 **/
@Data
public class Message {
    /**
     * 图片地址
     */
    private String imageUrl;
    /**
     * 寄生虫
     */
    private String content;
}
