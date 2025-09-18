package net.qrxa.framework.common.verification.service.impl;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.utils.RedisCache;
import net.qrxa.framework.common.verification.properties.VerificationProperties;
import net.qrxa.framework.common.verification.service.CodeVerificationService;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.VerificationCodeRequest;
import net.qrxa.model.response.VerificationCodeResponse;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 图形验证码服务实现
 * 直接实现图形验证码的生成、验证和管理，不再依赖CaptchaUtils
 * 
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CaptchaVerificationService implements CodeVerificationService {
    
    private final VerificationProperties verificationProperties;
    private final RedisCache redisCache;

    private static final Random RANDOM = new Random();
    
    @Override
    public VerificationCodeResponse generateCaptcha() {
        String uuid = UUID.randomUUID().toString();
        CaptchaResult result = generateCaptchaImage(uuid);
        
        return VerificationCodeResponse.builder()
                .key(result.getUuid())
                .image(result.getImage())
                .expireTime(result.getExpireTime())
                .type(result.getType())
                .build();
    }
    
    @Override
    public void sendCode(VerificationCodeRequest request) {
        // 图形验证码不支持主动发送，此方法为空实现
        log.warn("CaptchaVerificationService does not support sendCode method");
    }
    
    @Override
    public boolean verifyCode(String account, String code, VerificationCodeType type) {
        if (account == null || code == null) {
            return false;
        }

        // 对于图形验证码，account参数是UUID
        String key = SystemConstants.VerificationCode.CAPTCHA_PREFIX + account;
        String savedCode = redisCache.getCacheObject(key);

        if (savedCode != null && savedCode.equalsIgnoreCase(code)) {
            // 验证成功后立即删除验证码
            redisCache.deleteObject(key);
            return true;
        }
        return false;
    }
    
    @Override
    public void removeCode(String account, VerificationCodeType type) {
        if (account != null) {
            // 对于图形验证码，account参数是UUID
            String key = SystemConstants.VerificationCode.CAPTCHA_PREFIX + account;
            redisCache.deleteObject(key);
        }
    }
    
    @Override
    public VerificationCodeType getType() {
        return VerificationCodeType.CAPTCHA;
    }
    
    /**
     * 生成验证码图片
     * @param uuid 用于标识验证码的唯一ID
     * @return 包含验证码图片Base64编码和验证码文本的对象
     */
    private CaptchaResult generateCaptchaImage(String uuid) {
        int width = verificationProperties.getCaptcha().getWidth();
        int height = verificationProperties.getCaptcha().getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();

        // 设置背景色
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        // 绘制干扰线
        g2.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i < verificationProperties.getCaptcha().getInterferenceCount(); i++) {
            int x1 = RANDOM.nextInt(width);
            int y1 = RANDOM.nextInt(height);
            int x2 = RANDOM.nextInt(width);
            int y2 = RANDOM.nextInt(height);
            g2.drawLine(x1, y1, x2, y2);
        }

        // 生成验证码文本
        String code;
        String result;
        String type = verificationProperties.getCaptcha().getType();
        if ("math".equals(type)) {
            int num1 = RANDOM.nextInt(10);
            int num2 = RANDOM.nextInt(10);
            result = String.valueOf(num1 + num2);
            code = num1 + " + " + num2 + " = ?";
        } else {
            code = generateRandomString(verificationProperties.getCaptcha().getLength());
            result = code;
        }

        // 绘制验证码
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, verificationProperties.getCaptcha().getFontSize()));
        g2.drawString(code, 10, height - 20);
        g2.dispose();

        // 将验证码存入Redis
        String key = SystemConstants.VerificationCode.CAPTCHA_PREFIX + uuid;
        int expiration = verificationProperties.getCaptcha().getExpiration();
        redisCache.setCacheObject(key, result, expiration, TimeUnit.MINUTES);

        // 将图片转换为Base64
        String base64Image = imageToBase64(image);

        // 计算过期时间
        long expireTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(expiration);

        return new CaptchaResult(base64Image, uuid, expireTime, type);
    }
    
    /**
     * 生成随机字符串
     * @param length 字符串长度
     * @return 随机字符串
     */
    private String generateRandomString(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    /**
     * 将图片转换为Base64编码
     * @param image 图片
     * @return Base64编码字符串
     */
    private String imageToBase64(BufferedImage image) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            byte[] bytes = baos.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert image to Base64", e);
        }
    }
    
    /**
     * 验证码结果类（内部使用）
     */
    @Data
    private static class CaptchaResult {
        private String image;      // Base64编码的图片
        private String uuid;       // 验证码标识
        private Long expireTime;   // 过期时间（时间戳）
        private String type;       // 验证码类型（math/char）

        public CaptchaResult(String image, String uuid) {
            this.image = image;
            this.uuid = uuid;
            this.expireTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(5); // 默认5分钟
            this.type = "math"; // 默认为数学运算类型
        }

        public CaptchaResult(String image, String uuid, Long expireTime, String type) {
            this.image = image;
            this.uuid = uuid;
            this.expireTime = expireTime;
            this.type = type;
        }
    }
} 