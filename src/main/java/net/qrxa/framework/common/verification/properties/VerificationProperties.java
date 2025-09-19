package net.qrxa.framework.common.verification.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 验证码配置属性类
 *
 * <p>统一管理系统中所有验证码相关的配置参数，包括：</p>
 * <ul>
 *   <li>图形验证码配置 - 传统的图形验证码设置</li>
 *   <li>邮箱验证码配置 - 邮件发送相关参数</li>
 *   <li>滑块验证码配置 - 滑块验证码的图片尺寸和行为设置</li>
 *   <li>安全配置 - 验证码的安全策略和限制</li>
 * </ul>
 *
 * <p>所有配置项都从 application.yml 文件中的 {@code qrxa.verification} 前缀下读取，
 * 无硬编码默认值，确保配置的透明性和可维护性。</p>
 *
 * @author qrxa
 * @since 1.0.0
 * @see org.springframework.boot.context.properties.ConfigurationProperties
 */
@Data
@ConfigurationProperties(prefix = "qrxa.verification")
public class VerificationProperties {
    
    /**
     * 图形验证码配置
     *
     * <p>包含传统图形验证码的生成参数，如图片尺寸、字符长度、
     * 干扰线数量、字体大小等设置</p>
     */
    private CaptchaProperties captcha;
    
    /**
     * 邮箱验证码配置
     *
     * <p>包含邮件验证码的发送参数，如验证码长度、过期时间、
     * 邮件模板、主题前缀等设置</p>
     */
    private EmailProperties email;
    
    /**
     * 滑块验证码配置
     *
     * <p>包含滑块验证码的图片尺寸、滑块大小、容错范围、
     * 背景图片目录等设置</p>
     */
    private SliderProperties slider;
    
    /**
     * 安全配置
     *
     * <p>包含验证码的安全策略，如最大尝试次数、锁定时长、
     * IP校验、渐进式延迟、发送频率限制等设置</p>
     */
    private SecurityProperties security;

    /**
     * 图形验证码配置属性
     *
     * <p>定义传统图形验证码的生成参数，包括图片尺寸、验证码长度、
     * 过期时间、干扰元素等设置</p>
     */
    @Data
    public static class CaptchaProperties {

        /**
         * 验证码字符长度
         */
        private int length;

        /**
         * 验证码过期时间（分钟）
         */
        private int expiration;

        /**
         * 验证码类型，支持：math(数学运算)、char(字符)
         */
        private String type;

        /**
         * 验证码图片宽度（像素）
         */
        private int width;

        /**
         * 验证码图片高度（像素）
         */
        private int height;

        /**
         * 干扰线数量，用于增加识别难度
         */
        private int interferenceCount;

        /**
         * 验证码字体大小（像素）
         */
        private int fontSize;
    }

    /**
     * 邮箱验证码配置属性
     *
     * <p>定义邮件验证码的发送参数，包括验证码长度、过期时间、
     * 邮件模板、主题前缀等设置</p>
     */
    @Data
    public static class EmailProperties {

        /**
         * 邮件验证码字符长度
         */
        private int length;

        /**
         * 邮件验证码过期时间（分钟）
         */
        private int expiration;

        /**
         * 邮件模板名称，用于渲染邮件内容
         */
        private String template;

        /**
         * 邮件主题前缀，会自动拼接到邮件标题前
         */
        private String subjectPrefix;
    }

    /**
     * 滑块验证码配置属性
     *
     * <p>定义滑块验证码的图片尺寸、滑块大小、容错范围等参数，
     * 影响滑块验证码的显示效果和用户体验</p>
     */
    @Data
    public static class SliderProperties {

        /**
         * 滑块验证码过期时间（分钟）
         */
        private int expiration;

        /**
         * 背景图片宽度（像素），建议值：360
         */
        private int width;

        /**
         * 背景图片高度（像素），建议值：180
         */
        private int height;

        /**
         * 滑块尺寸（像素），正方形滑块的边长
         */
        private int sliderSize;

        /**
         * 容错像素范围，用户拖拽的允许误差值（±像素）
         */
        private int tolerancePixels;

        /**
         * 背景图片存储目录，相对于resources目录的路径
         */
        private String imageDir;
    }

    /**
     * 安全配置属性
     *
     * <p>定义验证码的安全策略和限制，包括尝试次数限制、锁定机制、
     * IP校验、渐进式延迟、发送频率限制等安全防护措施</p>
     */
    @Data
    public static class SecurityProperties {

        /**
         * 最大尝试次数，超过此次数将触发锁定机制
         */
        private int maxAttempts;

        /**
         * 锁定时长（分钟），验证失败达到上限后的锁定时间
         */
        private int lockDuration;

        /**
         * 是否校验IP地址，启用后同一IP的验证会被关联
         */
        private boolean ipVerify;

        /** 是否启用渐进式延迟，失败次数越多延迟越长 */
        private boolean progressiveDelay;

        /** 每小时验证码发送限制，防止恶意用户频繁申请验证码 */
        private int hourlyLimit;
    }
} 