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
import net.qrxa.model.enums.TranslatorType;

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
    private final TranslatorType translatorType;

    // 原始图像尺寸，用于坐标还原
    private int originalWidth;
    private int originalHeight;

    // Letterbox 预处理参数，用于后处理坐标还原
    private float letterboxScale;
    private int letterboxPadX;
    private int letterboxPadY;

    public YoloV8Translator(int inputWidth, int inputHeight, float confThreshold,
            float nmsThreshold, List<String> classLabels, TranslatorType translatorType) {
        this.inputWidth = inputWidth;
        this.inputHeight = inputHeight;
        this.confThreshold = confThreshold;
        this.nmsThreshold = nmsThreshold;
        // 确保列表可变，防止 UnsupportOperationException
        this.classLabels = classLabels != null ? new ArrayList<>(classLabels) : new ArrayList<>();
        this.translatorType = translatorType != null ? translatorType : TranslatorType.YOLO_V8;
    }

    // @Override
    // public NDList processInput(TranslatorContext ctx, Image input) {
    // NDManager manager = ctx.getNDManager();
    //
    // // 记录原始图像尺寸
    // originalWidth = input.getWidth();
    // originalHeight = input.getHeight();
    //
    // // 使用 DJL 图像工具进行 Resize
    // Image resized = input;
    // if (input.getWidth() != inputWidth || input.getHeight() != inputHeight) {
    // resized = input.resize(inputWidth, inputHeight, false);
    // }
    //
    // // 获取图像的 BufferedImage 用于纯 Java 处理
    // java.awt.image.BufferedImage bufferedImage = (java.awt.image.BufferedImage)
    // resized.getWrappedImage();
    //
    // // 使用纯 Java 创建 NCHW 格式的浮点数组
    // int channels = 3;
    // float[] data = new float[1 * channels * inputHeight * inputWidth];
    //
    // for (int y = 0; y < inputHeight; y++) {
    // for (int x = 0; x < inputWidth; x++) {
    // int rgb = bufferedImage.getRGB(x, y);
    // int r = (rgb >> 16) & 0xFF;
    // int g = (rgb >> 8) & 0xFF;
    // int b = rgb & 0xFF;
    //
    // // 归一化到 [0, 1] 并按 NCHW 格式存储
    // // batch=0, channel=0 (R), y, x
    // data[0 * channels * inputHeight * inputWidth + 0 * inputHeight * inputWidth +
    // y * inputWidth + x] = r
    // / 255.0f;
    // data[0 * channels * inputHeight * inputWidth + 1 * inputHeight * inputWidth +
    // y * inputWidth + x] = g
    // / 255.0f;
    // data[0 * channels * inputHeight * inputWidth + 2 * inputHeight * inputWidth +
    // y * inputWidth + x] = b
    // / 255.0f;
    // }
    // }
    //
    // // 直接创建正确 shape 的 NDArray，避免任何转换操作
    // NDArray array = manager.create(data, new ai.djl.ndarray.types.Shape(1,
    // channels, inputHeight, inputWidth));
    //
    // return new NDList(array);
    // }

    @Override
    public NDList processInput(TranslatorContext ctx, Image input) {
        NDManager manager = ctx.getNDManager();

        // 记录原始图像尺寸
        originalWidth = input.getWidth();
        originalHeight = input.getHeight();

        // --- 修改开始：使用 Letterbox 保持比例缩放 ---
        int w = input.getWidth();
        int h = input.getHeight();

        // 1. 计算缩放比例，取最小比率以适应目标尺寸
        float scale = Math.min((float) inputWidth / w, (float) inputHeight / h);
        int newW = (int) (w * scale);
        int newH = (int) (h * scale);

        // 2. 缩放图片
        Image resized = input.resize(newW, newH, true);
        java.awt.image.BufferedImage bufferedImage = (java.awt.image.BufferedImage) resized.getWrappedImage();

        // 3. 创建目标尺寸的灰色画布 (颜色 114 是 YOLO 的标准填充色)
        // 这里的数组大小是 1 * 3 * H * W
        float[] data = new float[3 * inputHeight * inputWidth];
        // 默认填充 114/255.0 (归一化后的灰色)
        java.util.Arrays.fill(data, 114.0f / 255.0f);

        // 4. 计算居中偏移量，并保存到成员变量供后处理使用
        int offsetX = (inputWidth - newW) / 2;
        int offsetY = (inputHeight - newH) / 2;

        // 保存 Letterbox 参数到成员变量
        this.letterboxScale = scale;
        this.letterboxPadX = offsetX;
        this.letterboxPadY = offsetY;

        // 5. 将缩放后的图片填入画布中心
        for (int y = 0; y < newH; y++) {
            for (int x = 0; x < newW; x++) {
                int rgb = bufferedImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // 计算在 data 数组中的位置 (NCHW 格式)
                // 目标位置 = (y + offsetY), (x + offsetX)
                int targetY = y + offsetY;
                int targetX = x + offsetX;

                int index = targetY * inputWidth + targetX;

                // 填充并归一化到 [0, 1]
                data[0 * inputHeight * inputWidth + index] = r / 255.0f;
                data[1 * inputHeight * inputWidth + index] = g / 255.0f;
                data[2 * inputHeight * inputWidth + index] = b / 255.0f;
            }
        }
        // --- 修改结束 ---

        NDArray array = manager.create(data, new ai.djl.ndarray.types.Shape(1, 3, inputHeight, inputWidth));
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

            // 解析形状: 自动识别 [1, 84, 8400] vs [1, 8400, 84]
            int numChannels, numAnchors;
            boolean isTransposed = false; // 标记是否为 [anchors, channels] 格式

            long dim1, dim2;
            if (shape.length == 3) {
                dim1 = shape[1];
                dim2 = shape[2];
            } else {
                dim1 = shape[0];
                dim2 = shape[1];
            }

            // 启发式判断：尝试使用 classLabels 来辅助判断
            // YOLOv8 输出通道数 = classes + 4
            // YOLOv5 输出通道数 = classes + 5 (x,y,w,h,obj,classes...)

            boolean isV5 = translatorType == TranslatorType.YOLO_V5;
            int offset = isV5 ? 5 : 4;

            int expectedChannels = !classLabels.isEmpty() ? classLabels.size() + offset : -1;

            if (expectedChannels > 0) {
                // 有明确的类别信息，优先匹配
                if (dim1 == expectedChannels) {
                    numChannels = (int) dim1;
                    numAnchors = (int) dim2;
                    isTransposed = false;
                    log.debug("基于类别数匹配: 标准格式 [channels={}, anchors={}]", numChannels, numAnchors);
                } else if (dim2 == expectedChannels) {
                    numChannels = (int) dim2;
                    numAnchors = (int) dim1;
                    isTransposed = true;
                    log.debug("基于类别数匹配: 转置格式 [buckets={}, channels={}]", numAnchors, numChannels);
                } else {
                    // 都不匹配，回退到大小比较
                    log.warn("输出维度与配置的类别数不匹配 (Expected: {}), 回退到启发式判断: {}", expectedChannels,
                            java.util.Arrays.toString(shape));
                    if (dim2 > dim1) {
                        numChannels = (int) dim1;
                        numAnchors = (int) dim2;
                        isTransposed = false;
                    } else {
                        numChannels = (int) dim2;
                        numAnchors = (int) dim1;
                        isTransposed = true;
                    }
                }
            } else {
                // 无类别信息，仅依靠 buckets vs channels 大小判断 (buckets 通常远大于 channels)
                if (dim2 > dim1) {
                    numChannels = (int) dim1;
                    numAnchors = (int) dim2;
                    isTransposed = false;
                } else {
                    numChannels = (int) dim2;
                    numAnchors = (int) dim1;
                    isTransposed = true;
                }
            }

            // 再次确认 numChannels
            // 如果是 V5, expected = numChannels - 5; 如果是 V8, expected = numChannels - 4
            int numClasses = classLabels.isEmpty() ? numChannels - offset : classLabels.size();

            // 记录调试信息 (仅在出错时或 debug 模式)
            if (log.isDebugEnabled()) {
                log.debug("YOLO Output Shape: {}, Channels: {}, Anchors: {}, Transposed: {}, Type: {}",
                        java.util.Arrays.toString(shape), numChannels, numAnchors, isTransposed, translatorType);
            }

            // 确保有可用的类别标签
            if (classLabels.isEmpty()) {
                for (int i = 0; i < numClasses; i++) {
                    classLabels.add("class_" + i);
                }
            }

            List<String> classNames = new ArrayList<>();
            List<Double> probabilities = new ArrayList<>();
            List<BoundingBox> boundingBoxes = new ArrayList<>();

            // 解析每个检测框
            List<float[]> detections = new ArrayList<>();

            // 预计算 offset
            int stride = isTransposed ? numChannels : numAnchors;

            for (int a = 0; a < numAnchors; a++) {
                // 1. 对于 YOLOv5，先获取 Objectness Score
                float objConf = 1.0f;
                if (isV5) {
                    if (isTransposed) {
                        // [anchors, channels] -> index 4 is objectness
                        int idx = a * stride + 4;
                        if (idx < rawData.length)
                            objConf = rawData[idx];
                    } else {
                        // [channels, anchors] -> row 4 is objectness
                        int idx = 4 * stride + a;
                        if (idx < rawData.length)
                            objConf = rawData[idx];
                    }

                    if (objConf < confThreshold)
                        continue; // 快速过滤
                }

                // 2. 查找该 Anchor 的最大类别分数
                float maxClassScore = 0;
                int maxClassIdx = 0;

                // 限制类别循环，防止越界
                int actualModelClasses = numChannels - offset;
                int loopClasses = Math.min(numClasses, actualModelClasses);

                for (int c = 0; c < loopClasses; c++) {
                    float classConf;
                    // V5 classes start at index 5, V8 at index 4
                    int classDataIdx = offset + c;

                    if (isTransposed) {
                        // [anchors, channels]
                        int index = a * stride + classDataIdx;
                        if (index >= rawData.length)
                            break;
                        classConf = rawData[index];
                    } else {
                        // [channels, anchors]
                        int index = classDataIdx * stride + a;
                        if (index >= rawData.length)
                            break;
                        classConf = rawData[index];
                    }

                    if (classConf > maxClassScore) {
                        maxClassScore = classConf;
                        maxClassIdx = c;
                    }
                }

                // 计算最终置信度
                float finalConf = isV5 ? objConf * maxClassScore : maxClassScore;

                // 过滤低置信度检测
                if (finalConf < confThreshold) {
                    continue;
                }

                // 2. 获取坐标 (CX, CY, W, H)
                float cx, cy, w, h;
                if (isTransposed) {
                    // [anchors, channels] -> 连续读取前4个值
                    int boxBase = a * stride;
                    cx = rawData[boxBase + 0];
                    cy = rawData[boxBase + 1];
                    w = rawData[boxBase + 2];
                    h = rawData[boxBase + 3];
                } else {
                    // [channels, anchors] -> 跨行读取
                    cx = rawData[0 * stride + a];
                    cy = rawData[1 * stride + a];
                    w = rawData[2 * stride + a];
                    h = rawData[3 * stride + a];
                }

                // 转换为 (x1, y1, x2, y2) 格式
                float x1 = cx - w / 2;
                float y1 = cy - h / 2;
                float x2 = cx + w / 2;
                float y2 = cy + h / 2;

                detections.add(new float[] { x1, y1, x2, y2, finalConf, maxClassIdx });
            }

            // 执行 NMS
            List<float[]> nmsResults = applyNMS(detections, nmsThreshold);

            boolean hasLoggedWarning = false;

            // 转换为 DetectedObjects
            for (float[] det : nmsResults) {
                // --- 修复开始：正确还原 Letterbox 坐标 ---
                // 1. 从模型输出坐标减去 Letterbox 填充偏移
                float x1Raw = det[0] - letterboxPadX;
                float y1Raw = det[1] - letterboxPadY;
                float x2Raw = det[2] - letterboxPadX;
                float y2Raw = det[3] - letterboxPadY;

                // 2. 除以缩放比例，还原到原始图像像素坐标
                float x1Orig = x1Raw / letterboxScale;
                float y1Orig = y1Raw / letterboxScale;
                float x2Orig = x2Raw / letterboxScale;
                float y2Orig = y2Raw / letterboxScale;

                // 3. 归一化到 [0, 1] 范围（相对于原始图像尺寸）
                double x = x1Orig / originalWidth;
                double y = y1Orig / originalHeight;
                double width = (x2Orig - x1Orig) / originalWidth;
                double height = (y2Orig - y1Orig) / originalHeight;
                // --- 修复结束 ---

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
                    // 仅记录一次警告
                    if (!hasLoggedWarning) {
                        log.warn("检测到越界类别索引: {} (Labels Size: {}). 使用默认名称。", classIdx, classLabels.size());
                        hasLoggedWarning = true;
                    }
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
