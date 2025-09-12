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

    /**
     * 连接池对象
     */
    private ConnectionPool connectionPool;

    /**
     * 连接池对象
     */
    private Dispatcher dispatcher;

    /**
     * 连接池对象
     */
    @Data
    public static class ConnectionPool{
        /**
         * 最大空闲连接数
         */
        private Integer maxIdleConnections;
        /**
         * 保持时间
         */
        private Integer keepAliveDuration;
    }

    /**
     * 控制器对象
     */
    @Data
    public static class Dispatcher{
        /**
         * 全局最大并发请求
         */
        private Integer maxRequests;
        /**
         * 每个主机最大并发
         */
        private Integer maxRequestsPerHost;
    }
}
