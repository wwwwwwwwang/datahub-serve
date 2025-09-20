package net.qrxa.framework.common.verification.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.utils.RedisCache;
import net.qrxa.framework.common.verification.properties.VerificationProperties;
import net.qrxa.framework.common.verification.service.base.CaptchaGenerationService;
import net.qrxa.framework.common.verification.service.base.PreVerificationService;
import net.qrxa.framework.common.verification.service.base.VerificationService;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.response.SliderVerificationCodeResponse;
import net.qrxa.model.response.VerificationCodeResponse;
import org.springframework.core.io.ClassPathResource;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 滑块验证码服务实现
 *
 * @author qrxa
 * @date 2024/09/19
 */
@Slf4j
@RequiredArgsConstructor
public class SliderVerificationService implements VerificationService, CaptchaGenerationService, PreVerificationService {

    private static final Random RANDOM = new Random();
    // 背景图片文件名数组
    private static final String[] BACKGROUND_IMAGES = {
            "1.jpg", "2.jpg", "3.jpg", "4.jpg", "5.jpg", "6.jpg",
            "7.jpg", "8.jpg", "9.jpg", "10.jpg", "11.jpg", "12.jpg",
            "13.jpg", "14.jpg", "15.jpg", "16.jpg", "17.jpg", "18.jpg"
    };
    // 滑块图片与形状边界之间的统一外衬，用于阴影与抗锯齿余量（需与 createSliderImage 保持一致）
    private static final int SLIDER_IMAGE_MARGIN = 3;

    private String buildRedisKey(String uuidOrAccount) {
        return SystemConstants.VerificationCode.SLIDER_PREFIX + uuidOrAccount;
    }
    private final RedisCache redisCache;
    private final VerificationProperties verificationProperties;

    @Override
    public VerificationCodeResponse generateCaptcha() {
        // 滑块验证码使用专门的方法
        SliderVerificationCodeResponse sliderResponse = generateSliderCaptcha();

        // 转换为通用的VerificationCodeResponse格式
        return VerificationCodeResponse.builder()
                .key(sliderResponse.getKey())
                .image(sliderResponse.getBackgroundImage()) // 主要图片使用背景图
                .expireTime(sliderResponse.getExpireTime())
                .type(sliderResponse.getType())
                .build();
    }

    /**
     * 生成滑块验证码
     *
     * @return 滑块验证码响应
     */
    public SliderVerificationCodeResponse generateSliderCaptcha() {
        log.info("开始生成滑块验证码");
        try {
            String uuid = UUID.randomUUID().toString();
            log.info("生成滑块验证码UUID: {}", uuid);

            // 随机选择背景图片
            String imageName = BACKGROUND_IMAGES[RANDOM.nextInt(BACKGROUND_IMAGES.length)];
            log.info("选择背景图片: {}", imageName);
            BufferedImage originalImage = loadBackgroundImage(imageName);

            // 调整图片大小
            int targetWidth = verificationProperties.getSlider().getWidth();
            int targetHeight = verificationProperties.getSlider().getHeight();
            BufferedImage backgroundImage = resizeImage(originalImage, targetWidth, targetHeight);
            log.info("背景图尺寸调整: 原始={}x{}, 目标={}x{}, 实际={}x{}",
                    originalImage.getWidth(), originalImage.getHeight(),
                    targetWidth, targetHeight,
                    backgroundImage.getWidth(), backgroundImage.getHeight());

            // 生成随机的滑块位置
            int sliderSize = verificationProperties.getSlider().getSliderSize();
            int x = RANDOM.nextInt(backgroundImage.getWidth() - sliderSize - 50) + 50; // 留边距
            int y = RANDOM.nextInt(backgroundImage.getHeight() - sliderSize - 20) + 10; // 留边距
            log.info("生成滑块位置坐标: x={}, y={}, 滑块尺寸: {}", x, y, sliderSize);

            // 创建滑块形状
            Shape sliderShape = createSliderShape(x, y, sliderSize);
            Rectangle shapeBounds = sliderShape.getBounds();
            int drawY = shapeBounds.y - (SLIDER_IMAGE_MARGIN / 2);

            log.info("滑块Y对齐信息: baseY={}, shapeBoundsY={}, marginHalf={}, drawY={}",
                    y, shapeBounds.y, (SLIDER_IMAGE_MARGIN / 2), drawY);

            // 从背景图中切出滑块
            BufferedImage sliderImage = createSliderImage(backgroundImage, sliderShape, sliderSize);
            log.info("滑块图片创建完成: 配置尺寸={}, 实际滑块图尺寸={}x{}",
                    sliderSize, sliderImage.getWidth(), sliderImage.getHeight());

            // 在背景图上挖出缺口
            createSliderHole(backgroundImage, sliderShape);

            // 将正确的X坐标存储到Redis
            String key = buildRedisKey(uuid);
            int expiration = verificationProperties.getSlider().getExpiration();
            redisCache.setCacheObject(key, x, expiration, TimeUnit.MINUTES);
            log.info("正确X坐标已存储到Redis: key={}, x={}, 过期时间: {}分钟", key, x, expiration);

            // 转换图片为Base64
            String backgroundBase64 = imageToBase64(backgroundImage);
            String sliderBase64 = imageToBase64(sliderImage);
            log.info("图片转换为Base64完成: 背景图长度={}, 滑块图长度={}",
                    backgroundBase64.length(), sliderBase64.length());

            // 计算过期时间
            long expireTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(expiration);

            SliderVerificationCodeResponse response = SliderVerificationCodeResponse.builder()
                    .key(uuid)
                    .backgroundImage(backgroundBase64)
                    .sliderImage(sliderBase64)
                    .expireTime(expireTime)
                    .type("slider")
                    // 返回给前端用于放置滑块图片左上角的Y坐标（已考虑形状边界与外衬）
                    .y(drawY)
                    .build();

            log.info("滑块验证码生成成功: UUID={}, 背景图={}, 背景图尺寸={}x{}, 滑块尺寸={}x{}, X坐标={}, Y坐标={}, 过期时间={}",
                    uuid, imageName, backgroundImage.getWidth(), backgroundImage.getHeight(),
                    sliderImage.getWidth(), sliderImage.getHeight(), x, y, expireTime);

            return response;

        } catch (Exception e) {
            log.error("生成滑块验证码失败", e);
            throw new RuntimeException("生成滑块验证码失败", e);
        }
    }


    @Override
    public boolean verifyCode(String account, String code, VerificationCodeType type) {
        if (account == null || code == null) {
            return false;
        }

        try {
            // 对于滑块验证码，account是UUID，code是X坐标
            String key = buildRedisKey(account);
            Integer correctX = redisCache.getCacheObject(key);

            if (correctX == null) {
                log.warn("滑块验证码已过期或不存在: {}", account);
                return false;
            }

            int userX = Integer.parseInt(code);

            // 验证X坐标是否在容错范围内
            int tolerance = verificationProperties.getSlider().getTolerancePixels();
            int difference = Math.abs(userX - correctX);
            boolean isValid = isPositionValid(correctX, userX);

            log.info("滑块验证码位置验证: account={}, 正确X={}, 用户X={}, 差值={}, 容错范围={}, 验证结果={}",
                    account, correctX, userX, difference, tolerance, isValid ? "通过" : "失败");

            if (isValid) {
                // 验证成功后立即删除验证码
                redisCache.deleteObject(key);
                log.info("滑块验证码验证成功，已删除缓存: {}", account);
            } else {
                log.warn("滑块验证码验证失败: account={}, 正确X={}, 用户X={}, 差值={}, 容错范围={}",
                        account, correctX, userX, difference, tolerance);
            }

            return isValid;

        } catch (NumberFormatException e) {
            log.warn("滑块验证码参数格式错误: {}", code);
            return false;
        } catch (Exception e) {
            log.error("滑块验证码验证异常", e);
            return false;
        }
    }

    @Override
    public void removeCode(String account, VerificationCodeType type) {
        if (account != null) {
            String key = buildRedisKey(account);
            redisCache.deleteObject(key);
        }
    }

    @Override
    public VerificationCodeType getType() {
        return VerificationCodeType.SLIDER;
    }

    /**
     * 预验证滑块验证码
     * 只验证位置是否正确，不删除验证码（供预验证使用）
     *
     * @param account 验证码标识key
     * @param code    X坐标字符串
     * @return 验证结果详情
     */
    public Map<String, Object> preVerifyCode(String account, String code) {
        Map<String, Object> result = new HashMap<>();

        try {
            // 参数验证
            if (account == null || code == null) {
                result.put("success", false);
                result.put("message", "参数不能为空");
                return result;
            }

            // 获取存储的正确X坐标
            String key = SystemConstants.VerificationCode.CAPTCHA_PREFIX + account;
            Integer correctX = redisCache.getCacheObject(key);

            if (correctX == null) {
                result.put("success", false);
                result.put("message", "验证码已过期，请刷新后重试");
                return result;
            }

            // 验证X坐标
            int userX = Integer.parseInt(code);
            int tolerance = verificationProperties.getSlider().getTolerancePixels();
            int difference = Math.abs(userX - correctX);
            boolean isValid = isPositionValid(correctX, userX);

            result.put("success", isValid);
            result.put("message", isValid ? "验证成功" : "验证失败，请重试");
            if (isValid) {
                result.put("token", account); // 返回验证码key，供后续业务接口使用
            }

            log.info("滑块预验证完成: account={}, 正确X={}, 用户X={}, 差值={}, 容错范围={}, 结果={}",
                    account, correctX, userX, difference, tolerance, isValid ? "通过" : "失败");

            return result;

        } catch (NumberFormatException e) {
            log.warn("滑块验证码参数格式错误: {}", code);
            result.put("success", false);
            result.put("message", "验证码格式错误");
            return result;
        } catch (Exception e) {
            log.error("滑块预验证异常: account={}, code={}", account, code, e);
            result.put("success", false);
            result.put("message", "验证失败，请重试");
            return result;
        }
    }

    /**
     * 验证滑块位置是否在容错范围内
     *
     * @param correctX 正确的X坐标
     * @param userX    用户拖拽的X坐标
     * @return 是否验证通过
     */
    private boolean isPositionValid(int correctX, int userX) {
        int tolerance = verificationProperties.getSlider().getTolerancePixels();
        return Math.abs(userX - correctX) <= tolerance;
    }

    /**
     * 加载背景图片
     */
    private BufferedImage loadBackgroundImage(String imageName) throws IOException {
        String imagePath = verificationProperties.getSlider().getImageDir() + "/" + imageName;
        ClassPathResource resource = new ClassPathResource(imagePath);

        try (InputStream inputStream = resource.getInputStream()) {
            return ImageIO.read(inputStream);
        }
    }

    /**
     * 调整图片大小
     */
    private BufferedImage resizeImage(BufferedImage original, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(original, 0, 0, width, height, null);
        g2d.dispose();
        return resized;
    }

    /**
     * 创建滑块形状（圆角矩形 + 小圆凸起）
     */
    private Shape createSliderShape(int x, int y, int size) {
        // 创建主要的圆角矩形
        RoundRectangle2D mainShape = new RoundRectangle2D.Float(x, y, size, size, 8, 8);

        // 创建右侧小圆凸起
        int circleSize = size / 3;
        Ellipse2D rightCircle = new Ellipse2D.Float(
                x + size - circleSize / 2,
                y + size / 2 - circleSize / 2,
                circleSize,
                circleSize
        );

        // 创建上侧小圆凸起
        Ellipse2D topCircle = new Ellipse2D.Float(
                x + size / 2 - circleSize / 2,
                y - circleSize / 2,
                circleSize,
                circleSize
        );

        // 合并形状
        Area area = new Area(mainShape);
        area.add(new Area(rightCircle));
        area.add(new Area(topCircle));

        return area;
    }

    /**
     * 创建滑块图片（修复版本）
     */
    private BufferedImage createSliderImage(BufferedImage background, Shape sliderShape, int size) {
        Rectangle bounds = sliderShape.getBounds();

        // 使用实际边界尺寸 + 小边距，确保滑块图片与缺口尺寸匹配
        // 去除描边并添加轻量阴影，需略增外衬
        int margin = 3;
        int imageWidth = bounds.width + margin;
        int imageHeight = bounds.height + margin;

        BufferedImage sliderImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = sliderImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        log.info("滑块形状详细信息: 配置尺寸={}, 形状边界={}x{} at ({},{}), 滑块图片尺寸={}x{}",
                size, bounds.width, bounds.height, bounds.x, bounds.y, imageWidth, imageHeight);

        try {
            // 方法1：直接从背景图复制对应区域（更精确）
            BufferedImage sliderContent = background.getSubimage(
                    bounds.x, bounds.y, bounds.width, bounds.height
            );

            // 将内容绘制到滑块图片的中心位置
            int contentX = margin / 2;
            int contentY = margin / 2;
            g2d.drawImage(sliderContent, contentX, contentY, null);

            // 创建用于绘制阴影/高光的形状（相对于滑块图片坐标系）
            Shape localShape = AffineTransform.getTranslateInstance(
                    contentX - bounds.x,
                    contentY - bounds.y
            ).createTransformedShape(sliderShape);

            // 应用形状遮罩，只保留滑块形状内的内容
            BufferedImage maskedImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D maskG2d = maskedImage.createGraphics();
            maskG2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            maskG2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            // 设置裁剪区域为滑块形状
            maskG2d.setClip(localShape);
            maskG2d.drawImage(sliderImage, 0, 0, null);

            // 重置裁剪，添加轻量阴影增强可见性（不改变几何）
            maskG2d.setClip(null);
            // 阴影：在形状下方微移绘制半透明黑色
            {
                BufferedImage shadow = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
                Graphics2D shadowG = shadow.createGraphics();
                shadowG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                shadowG.translate(1, 1);
                shadowG.setColor(new Color(0, 0, 0, 40));
                shadowG.fill(localShape);
                shadowG.dispose();
                maskG2d.drawImage(shadow, 0, 0, null);
            }
            // 高光：在形状顶部轻微内侧绘制半透明白色描边（极细，不影响几何匹配）
            {
                maskG2d.setColor(new Color(255, 255, 255, 60));
                maskG2d.setStroke(new BasicStroke(0.5f));
                maskG2d.draw(localShape);
            }

            maskG2d.dispose();
            g2d.dispose();

            log.info("滑块图片偏移计算: contentX={}, contentY={}, 边界偏移=({},{})",
                    contentX, contentY, contentX - bounds.x, contentY - bounds.y);

            return maskedImage;

        } catch (Exception e) {
            // 如果直接复制失败，使用备用方法
            log.warn("直接复制滑块区域失败，使用备用方法: {}", e.getMessage());

            g2d.dispose();
            return createSliderImageFallback(background, sliderShape, bounds, imageWidth, imageHeight, margin);
        }
    }

    /**
     * 创建滑块图片的备用方法
     */
    private BufferedImage createSliderImageFallback(BufferedImage background, Shape sliderShape,
                                                    Rectangle bounds, int imageWidth, int imageHeight, int margin) {
        BufferedImage sliderImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = sliderImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        // 计算正确的偏移量
        int offsetX = margin / 2 - bounds.x;
        int offsetY = margin / 2 - bounds.y;

        // 创建变换后的形状用于裁剪
        AffineTransform transform = AffineTransform.getTranslateInstance(offsetX, offsetY);
        Shape transformedShape = transform.createTransformedShape(sliderShape);

        // 使用变换后的形状作为裁剪区域
        g2d.setClip(transformedShape);

        // 绘制背景图（使用相同的偏移）
        g2d.drawImage(background, offsetX, offsetY, null);

        // 重置裁剪并添加轻量阴影/高光（不改变几何）
        g2d.setClip(null);
        // 阴影
        {
            BufferedImage shadow = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D shadowG = shadow.createGraphics();
            shadowG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            shadowG.translate(1, 1);
            shadowG.setColor(new Color(0, 0, 0, 40));
            shadowG.fill(transformedShape);
            shadowG.dispose();
            g2d.drawImage(shadow, 0, 0, null);
        }
        // 高光
        {
            g2d.setColor(new Color(255, 255, 255, 60));
            g2d.setStroke(new BasicStroke(0.5f));
            g2d.draw(transformedShape);
        }

        g2d.dispose();

        log.info("备用方法滑块图片偏移: offsetX={}, offsetY={}", offsetX, offsetY);
        return sliderImage;
    }

    /**
     * 在背景图上挖出滑块缺口
     */
    private void createSliderHole(BufferedImage background, Shape sliderShape) {
        Rectangle bounds = sliderShape.getBounds();
        log.info("缺口挖掘信息: 背景图尺寸={}x{}, 滑块形状边界={}x{} at ({},{})",
                background.getWidth(), background.getHeight(),
                bounds.width, bounds.height, bounds.x, bounds.y);

        Graphics2D g2d = background.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2d.setComposite(AlphaComposite.Clear);
        g2d.fill(sliderShape);

        // 不再绘制缺口描边，避免视觉上放大缺口

        g2d.dispose();
    }

    /**
     * 将图片转换为Base64编码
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
}