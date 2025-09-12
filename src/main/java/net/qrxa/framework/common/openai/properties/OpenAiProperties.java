package net.qrxa.framework.common.openai.properties;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 本地存储属性配置
 *
 * @author
 * @date 2017-12-19
 */
/**RefreshScope 是spring cloud提供的一种特殊的scope实现，用来实现配置、实例热加载*/

/**读取配置中心的配置*/
@ConfigurationProperties(prefix = "qrxa.openai")
@Data
@Slf4j
public class OpenAiProperties {
    /**
     * apiKey
     */
    private String apiKey;
    /**
     * modelID
     */
    private String modelId;
    /**
     * thinking 深度思考模式
     * enabled 开启
     * disabled 关闭
     * auto  自动
     */
    private String thinking;
    /**
     * 系统提示词
     */
    private String systemPrompt;
    /**
     * 图片提示词
     */
    private String imagePrompt;
}
