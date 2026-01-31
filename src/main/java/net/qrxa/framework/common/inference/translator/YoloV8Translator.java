package net.qrxa.framework.common.inference.translator;

import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.output.DetectedObjects;
import ai.djl.modality.cv.output.Rectangle;
import ai.djl.modality.cv.output.BoundingBox;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDList;
import ai.djl.ndarray.NDManager;
import ai.djl.translate.Batchifier;
import ai.djl.translate.Translator;
import ai.djl.translate.TranslatorContext;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * YOLOv8 目标检测翻译器
 * 处理 YOLOv8 模型的预处理和后处理
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Slf4j
public class YoloV8Translator implements Translator<Image, DetectedObjects> {

    private final int inputWidth;
    private final int inputHeight;
    private final float confThreshold;
    private final float nmsThreshold;
    private final List<String> classLabels;

    // 原始图像尺寸，用于坐标还原
    private int originalWidth;
    private int originalHeight;

    public YoloV8Translator(int inputWidth, int inputHeight, float confThreshold,
            float nmsThreshold, List<String> classLabels) {
        this.inputWidth = inputWidth;
        this.inputHeight = inputHeight;
        this.confThreshold = confThreshold;
        this.nmsThreshold = nmsThreshold;
        this.classLabels = classLabels != null ? classLabels : new ArrayList<>();
    }

    @Override
    public NDList processInput(TranslatorContext ctx, Image input) {
        NDManager manager = ctx.getNDManager();

        // 记录原始图像尺寸
        originalWidth = input.getWidth();
        originalHeight = input.getHeight();

        // 使用 DJL 图像工具进行 Resize
        Image resized = input;
        if (input.getWidth() != inputWidth || input.getHeight() != inputHeight) {
            resized = input.resize(inputWidth, inputHeight, false);
        }

        // 获取图像的 BufferedImage 用于纯 Java 处理
        java.awt.image.BufferedImage bufferedImage = (java.awt.image.BufferedImage) resized.getWrappedImage();

        // 使用纯 Java 创建 NCHW 格式的浮点数组
        int channels = 3;
        float[] data = new float[1 * channels * inputHeight * inputWidth];

        for (int y = 0; y < inputHeight; y++) {
            for (int x = 0; x < inputWidth; x++) {
                int rgb = bufferedImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // 归一化到 [0, 1] 并按 NCHW 格式存储
                // batch=0, channel=0 (R), y, x
                data[0 * channels * inputHeight * inputWidth + 0 * inputHeight * inputWidth + y * inputWidth + x] = r
                        / 255.0f;
                data[0 * channels * inputHeight * inputWidth + 1 * inputHeight * inputWidth + y * inputWidth + x] = g
                        / 255.0f;
                data[0 * channels * inputHeight * inputWidth + 2 * inputHeight * inputWidth + y * inputWidth + x] = b
                        / 255.0f;
            }
        }

        // 直接创建正确 shape 的 NDArray，避免任何转换操作
        NDArray array = manager.create(data, new ai.djl.ndarray.types.Shape(1, channels, inputHeight, inputWidth));

        return new NDList(array);
    }

    @Override
    public DetectedObjects processOutput(TranslatorContext ctx, NDList list) {
        try {
            // YOLOv8 输出格式: [1, 84, 8400] 或 [84, 8400] (numClasses+4, numAnchors)
            NDArray output = list.singletonOrThrow();

            // 直接获取原始数据，避免使用 squeeze/transpose 等不兼容操作
            float[] rawData = output.toFloatArray();
            long[] shape = output.getShape().getShape();

            // 解析形状
            int numChannels, numAnchors;
            boolean hasBatchDim = shape.length == 3;
            if (hasBatchDim) {
                // [1, 84, 8400]
                numChannels = (int) shape[1];
                numAnchors = (int) shape[2];
            } else {
                // [84, 8400]
                numChannels = (int) shape[0];
                numAnchors = (int) shape[1];
            }

            int numClasses = classLabels.isEmpty() ? numChannels - 4 : classLabels.size();
            
            // 记录调试信息 (仅在出错时或 debug 模式)
            if (log.isDebugEnabled()) {
                log.debug("YOLOv8 Output Shape: {}, Channels: {}, Anchors: {}, ConfigClasses: {}", 
                        java.util.Arrays.toString(shape), numChannels, numAnchors, classLabels.size());
            }

            List<String> classNames = new ArrayList<>();
            List<Double> probabilities = new ArrayList<>();
            List<BoundingBox> boundingBoxes = new ArrayList<>();

            // 解析每个检测框 - 使用纯 Java 手动转置访问
            List<float[]> detections = new ArrayList<>();
            
            // 预计算偏移量
            int stride = numAnchors;
            
            for (int a = 0; a < numAnchors; a++) {
                // 找到最大类别置信度
                float maxConf = 0;
                int maxClassIdx = 0;
                
                // 遍历所有类别
                // 注意：这里必须限制 c < numChannels - 4，防止 rawData 越界
                // 如果模型实际输出类别数(numChannels-4)比配置的类别数(numClasses)少，以模型输出为准
                int actualModelClasses = numChannels - 4;
                int loopClasses = Math.min(numClasses, actualModelClasses);

                for (int c = 0; c < loopClasses; c++) {
                    // rawData 索引计算: (4 + c) * stride + a
                    int index = (4 + c) * stride + a;
                    if (index >= rawData.length) break; // 防御性检查
                    
                    float conf = rawData[index];
                    if (conf > maxConf) {
                        maxConf = conf;
                        maxClassIdx = c;
                    }
                }

                // 过滤低置信度检测
                if (maxConf < confThreshold) {
                    continue;
                }

                // 手动转置获取坐标
                float cx = rawData[0 * stride + a];
                float cy = rawData[1 * stride + a];
                float w = rawData[2 * stride + a];
                float h = rawData[3 * stride + a];

                // 转换为 (x1, y1, x2, y2) 格式
                float x1 = cx - w / 2;
                float y1 = cy - h / 2;
                float x2 = cx + w / 2;
                float y2 = cy + h / 2;

                detections.add(new float[] { x1, y1, x2, y2, maxConf, maxClassIdx });
            }

            // 执行 NMS
            List<float[]> nmsResults = applyNMS(detections, nmsThreshold);

            // 转换为 DetectedObjects
            for (float[] det : nmsResults) {
                // 归一化坐标
                double x = det[0] / inputWidth;
                double y = det[1] / inputHeight;
                double width = (det[2] - det[0]) / inputWidth;
                double height = (det[3] - det[1]) / inputHeight;

                // 限制在 [0, 1] 范围内
                x = Math.max(0, Math.min(1, x));
                y = Math.max(0, Math.min(1, y));
                width = Math.max(0, Math.min(1 - x, width));
                height = Math.max(0, Math.min(1 - y, height));

                int classIdx = (int) det[5];
                String className;
                
                // 安全获取各类别名称
                if (classIdx >= 0 && classIdx < classLabels.size()) {
                    className = classLabels.get(classIdx);
                } else {
                    // 记录一次警告
                    log.warn("检测到越界类别索引: {} (Labels Size: {}). 使用默认名称。", classIdx, classLabels.size());
                    className = "class_" + classIdx;
                }

                classNames.add(className);
                probabilities.add((double) det[4]);
                boundingBoxes.add(new Rectangle(x, y, width, height));
            }

            return new DetectedObjects(classNames, probabilities, boundingBoxes);
            
        } catch (Exception e) {
            log.error("YOLOv8 后处理发生异常: {}", e.getMessage(), e);
            // 返回空结果而不是抛出异常，避免整个服务崩溃
            return new DetectedObjects(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }
    }

    /**
     * 应用非极大值抑制 (NMS)
     */
    private List<float[]> applyNMS(List<float[]> detections, float iouThreshold) {
        // 按置信度排序
        detections.sort((a, b) -> Float.compare(b[4], a[4]));

        List<float[]> results = new ArrayList<>();
        boolean[] suppressed = new boolean[detections.size()];

        for (int i = 0; i < detections.size(); i++) {
            if (suppressed[i])
                continue;

            float[] det = detections.get(i);
            results.add(det);

            for (int j = i + 1; j < detections.size(); j++) {
                if (suppressed[j])
                    continue;

                // 只对同类别进行 NMS
                if (det[5] != detections.get(j)[5])
                    continue;

                float iou = calculateIoU(det, detections.get(j));
                if (iou > iouThreshold) {
                    suppressed[j] = true;
                }
            }
        }

        return results;
    }

    /**
     * 计算 IoU
     */
    private float calculateIoU(float[] a, float[] b) {
        float x1 = Math.max(a[0], b[0]);
        float y1 = Math.max(a[1], b[1]);
        float x2 = Math.min(a[2], b[2]);
        float y2 = Math.min(a[3], b[3]);

        float intersection = Math.max(0, x2 - x1) * Math.max(0, y2 - y1);
        float areaA = (a[2] - a[0]) * (a[3] - a[1]);
        float areaB = (b[2] - b[0]) * (b[3] - b[1]);
        float union = areaA + areaB - intersection;

        return union > 0 ? intersection / union : 0;
    }

    @Override
    public Batchifier getBatchifier() {
        return null;
    }
}
