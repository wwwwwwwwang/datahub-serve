package net.qrxa.framework.common.onnx.properties;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 本地存储属性配置
 *
 * @author
 * @date 2017-12-19
 * RefreshScope 是spring cloud提供的一种特殊的scope实现，用来实现配置、实例热加载
 */
/**RefreshScope 是spring cloud提供的一种特殊的scope实现，用来实现配置、实例热加载*/

/**读取配置中心的配置*/
@ConfigurationProperties(prefix = "qrxa.onnx")
@Data
@Slf4j
public class OnnxProperties {

    /**
     * YOLOv5模型默认输入尺寸
     * */
    private Integer defaultInputSize = 640;

    /**
     * 默认置信度阈值
     * */
    private float defaultConfThreshold = 0.4f;

    /**
     * 默认IoU阈值
     * */
    private float defaultIouThreshold = 0.45f;
}
