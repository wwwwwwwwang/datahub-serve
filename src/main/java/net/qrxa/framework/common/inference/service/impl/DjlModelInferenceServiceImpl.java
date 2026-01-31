package net.qrxa.framework.common.inference.service.impl;

import ai.djl.inference.Predictor;
import ai.djl.modality.Classifications;
import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.ImageFactory;
import ai.djl.modality.cv.output.BoundingBox;
import ai.djl.modality.cv.output.DetectedObjects;
import ai.djl.modality.cv.output.Rectangle;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.inference.config.InferenceProperties;
import net.qrxa.framework.common.inference.entity.InferenceResult;
import net.qrxa.framework.common.inference.manager.ModelCacheManager;
import net.qrxa.framework.common.inference.service.ModelInferenceService;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import net.qrxa.model.entity.Model;
import net.qrxa.model.enums.TranslatorType;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DJL 模型推理服务实现
 * 由 InferenceAutoConfiguration 注册为 Bean
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Slf4j
@RequiredArgsConstructor
public class DjlModelInferenceServiceImpl implements ModelInferenceService {

    private final ModelCacheManager modelCacheManager;
    private final InferenceProperties inferenceProperties;
    private final StorageProperties storageProperties;

    @Override
    public InferenceResult<?> predict(Model model, String imagePath) {
        TranslatorType type = model.getTranslatorTypeOrDefault();

        switch (type) {
            case YOLO_V5:
            case YOLO_V8:
            case YOLO_V11:
                return detectObjects(model, imagePath);
            case CLASSIFICATION:
                return classifyImage(model, imagePath);
            case RAW:
            default:
                return rawInference(model, imagePath);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public InferenceResult<?> detectObjects(Model model, String imagePath) {
        long startTime = System.currentTimeMillis();
        Predictor<Image, DetectedObjects> predictor = null;

        try {
            // 构建完整路径
            String fullImagePath = buildFullPath(imagePath);
            String fullModelPath = buildFullPath(model.getPath());

            // 验证文件存在
            validateFileExists(fullImagePath, "图片");
            validateFileExists(fullModelPath, "模型");

            // 加载图片
            Image image = ImageFactory.getInstance().fromFile(Paths.get(fullImagePath));

            // 获取 Predictor
            predictor = modelCacheManager.borrowPredictor(model, fullModelPath);

            // 执行推理
            DetectedObjects detections = predictor.predict(image);

            long inferenceTime = System.currentTimeMillis() - startTime;
            log.info("目标检测完成: 检测到 {} 个目标, 耗时 {}ms", detections.getNumberOfObjects(), inferenceTime);

            // 绘制检测结果并保存
            String resultImagePath = drawAndSaveDetections(image, detections, fullImagePath);

            // 转换为自定义结果格式
            List<Map<String, Object>> resultList = convertDetections(detections);

            return InferenceResult.success(resultList, model.getTranslatorTypeOrDefault(),
                    resultImagePath.replace(storageProperties.getLocation(), ""), inferenceTime);

        } catch (Exception e) {
            log.error("目标检测失败: {}", e.getMessage(), e);
            return InferenceResult.failure(e);
        } finally {
            if (predictor != null) {
                modelCacheManager.returnPredictor(model, predictor);
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public InferenceResult<?> classifyImage(Model model, String imagePath) {
        long startTime = System.currentTimeMillis();
        Predictor<Image, Classifications> predictor = null;

        try {
            // 构建完整路径
            String fullImagePath = buildFullPath(imagePath);
            String fullModelPath = buildFullPath(model.getPath());

            // 验证文件存在
            validateFileExists(fullImagePath, "图片");
            validateFileExists(fullModelPath, "模型");

            // 加载图片
            Image image = ImageFactory.getInstance().fromFile(Paths.get(fullImagePath));

            // 获取 Predictor
            predictor = modelCacheManager.borrowPredictor(model, fullModelPath);

            // 执行推理
            Classifications classifications = predictor.predict(image);

            long inferenceTime = System.currentTimeMillis() - startTime;
            log.info("图像分类完成: top={}, 耗时 {}ms", classifications.best().getClassName(), inferenceTime);

            // 转换为自定义结果格式
            List<Map<String, Object>> resultList = convertClassifications(classifications);

            return InferenceResult.success(resultList, TranslatorType.CLASSIFICATION, inferenceTime);

        } catch (Exception e) {
            log.error("图像分类失败: {}", e.getMessage(), e);
            return InferenceResult.failure(e);
        } finally {
            if (predictor != null) {
                modelCacheManager.returnPredictor(model, predictor);
            }
        }
    }

    /**
     * 原始推理 (不进行特殊后处理)
     */
    @SuppressWarnings("unchecked")
    private InferenceResult<?> rawInference(Model model, String imagePath) {
        long startTime = System.currentTimeMillis();
        Predictor<Image, float[]> predictor = null;

        try {
            String fullImagePath = buildFullPath(imagePath);
            String fullModelPath = buildFullPath(model.getPath());

            validateFileExists(fullImagePath, "图片");
            validateFileExists(fullModelPath, "模型");

            Image image = ImageFactory.getInstance().fromFile(Paths.get(fullImagePath));
            predictor = modelCacheManager.borrowPredictor(model, fullModelPath);

            float[] result = predictor.predict(image);

            long inferenceTime = System.currentTimeMillis() - startTime;
            log.info("原始推理完成: 输出长度={}, 耗时 {}ms", result.length, inferenceTime);

            return InferenceResult.success(result, TranslatorType.RAW, inferenceTime);

        } catch (Exception e) {
            log.error("原始推理失败: {}", e.getMessage(), e);
            return InferenceResult.failure(e);
        } finally {
            if (predictor != null) {
                modelCacheManager.returnPredictor(model, predictor);
            }
        }
    }

    @Override
    public void evictModelCache(Model model) {
        modelCacheManager.evict(model);
    }

    @Override
    public String getCacheStats() {
        return modelCacheManager.getCacheStats();
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 构建完整路径 (与 ONNX 服务保持一致)
     */
    private String buildFullPath(String relativePath) {
        if (relativePath == null) {
            throw new IllegalArgumentException("路径不能为空");
        }
        // 与 ONNX 服务保持一致的路径拼接方式
        return storageProperties.getLocation() + relativePath;
    }

    /**
     * 验证文件存在
     */
    private void validateFileExists(String path, String type) throws IOException {
        Path filePath = Paths.get(path);
        if (!Files.exists(filePath)) {
            throw new IOException(type + "文件不存在: " + path);
        }
    }

    /**
     * 绘制检测结果并保存
     */
    private String drawAndSaveDetections(Image image, DetectedObjects detections, String originalPath) {
        try {
            // 使用 Java2D 绘制
            BufferedImage bufferedImage = (BufferedImage) image.getWrappedImage();
            Graphics2D g2d = bufferedImage.createGraphics();

            // 1. 开启抗锯齿
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 设置字体
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            FontMetrics fm = g2d.getFontMetrics();

            int imgWidth = bufferedImage.getWidth();
            int imgHeight = bufferedImage.getHeight();

            // 绘制每个检测框
            for (int i = 0; i < detections.getNumberOfObjects(); i++) {
                Classifications.Classification item = detections.item(i);
                DetectedObjects.DetectedObject obj = (DetectedObjects.DetectedObject) item;
                BoundingBox box = obj.getBoundingBox();
                Rectangle rect = box.getBounds();

                // 转换归一化坐标到像素坐标
                int x = (int) (rect.getX() * imgWidth);
                int y = (int) (rect.getY() * imgHeight);
                int w = (int) (rect.getWidth() * imgWidth);
                int h = (int) (rect.getHeight() * imgHeight);

                // 2. 基于类名的确定性着色 (限制在暖色调/红色系)
                String className = obj.getClassName();
                // 限制色相范围: 330°(紫红) -> 0°(红) -> 60°(黄)
                // 跨度 90度，确保整体偏红但仍有区分度
                int distinctBuckets = 90; 
                int angleOffset = (className.hashCode() & 0x7fffffff) % distinctBuckets;
                float hue = ((330 + angleOffset) % 360) / 360f;
                
                // 极高饱和度与亮度，确保醒目
                Color color = Color.getHSBColor(hue, 0.95f, 1.0f);

                // 3. 设置绘制样式 (加粗线条)
                g2d.setColor(color);
                g2d.setStroke(new BasicStroke(3.0f)); 
                g2d.drawRect(x, y, w, h);

                // 4. 准备标签文字
                String label = String.format("%s: %.2f", className, obj.getProbability());
                Rectangle2D textRect = fm.getStringBounds(label, g2d);

                // 5. 绘制标签背景矩形 (增强对比度)
                int labelHeight = (int) textRect.getHeight();
                int labelWidth = (int) textRect.getWidth();
                
                // 绘制实心背景块
                g2d.fillRect(x, y - labelHeight - 4, labelWidth + 10, labelHeight + 4);

                // 6. 绘制标签文字
                // 自动计算对比色（高亮背景配黑字）
                g2d.setColor(Color.BLACK); 
                g2d.drawString(label, x + 5, y - 4);
            }

            g2d.dispose();

            // 保存结果图片
            String resultPath = originalPath.replace(".", "_result.");
            File outputFile = new File(resultPath);
            ImageIO.write(bufferedImage, "jpg", outputFile);

            log.debug("检测结果已保存: {}", resultPath);
            return resultPath;

        } catch (Exception e) {
            log.warn("绘制检测结果失败: {}", e.getMessage());
            return originalPath;
        }
    }

    /**
     * 转换检测结果为 Map 格式
     */
    private List<Map<String, Object>> convertDetections(DetectedObjects detections) {
        List<Map<String, Object>> results = new ArrayList<>();

        for (int i = 0; i < detections.getNumberOfObjects(); i++) {
            Classifications.Classification item = detections.item(i);
            DetectedObjects.DetectedObject obj = (DetectedObjects.DetectedObject) item;
            Map<String, Object> detection = new HashMap<>();
            detection.put("className", obj.getClassName());
            detection.put("probability", obj.getProbability());

            BoundingBox box = obj.getBoundingBox();
            Rectangle rect = box.getBounds();
            Map<String, Double> boxMap = new HashMap<>();
            boxMap.put("x", rect.getX());
            boxMap.put("y", rect.getY());
            boxMap.put("width", rect.getWidth());
            boxMap.put("height", rect.getHeight());
            detection.put("boundingBox", boxMap);

            results.add(detection);
        }

        return results;
    }

    /**
     * 转换分类结果为 Map 格式
     */
    private List<Map<String, Object>> convertClassifications(Classifications classifications) {
        List<Map<String, Object>> results = new ArrayList<>();

        for (Classifications.Classification item : classifications.items()) {
            Map<String, Object> classification = new HashMap<>();
            classification.put("className", item.getClassName());
            classification.put("probability", item.getProbability());
            results.add(classification);
        }

        return results;
    }
}
