package net.qrxa.framework.common.onnx.service.Impl;

import ai.onnxruntime.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.onnx.entity.DetectResult;
import net.qrxa.framework.common.onnx.properties.OnnxProperties;
import net.qrxa.framework.common.onnx.service.PredictService;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import org.bytedeco.javacpp.Loader;
import org.bytedeco.javacpp.indexer.FloatIndexer;
import org.bytedeco.opencv.global.opencv_core;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Point;
import org.bytedeco.opencv.opencv_core.Scalar;
import org.bytedeco.opencv.opencv_core.Size;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.math.BigDecimal;
import java.nio.FloatBuffer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @ClassName CocciDiaPredictService
 * @Desc 球虫预测服务 - 内存优化版本
 * @Author wangjian
 * @Date 2025/9/8 11:46
 * @Version 1.0
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class PredictServiceImpl implements PredictService {

    /**
     * ONNX属性
     */
    private final OnnxProperties properties;

    /**
     * 存储属性
     */
    private final StorageProperties storageProperties;

    /**
     * 模型会话缓存，避免重复加载
     */
    private final Map<String, OrtSession> sessionCache = new ConcurrentHashMap<>();

    /**
     * ONNX环境
     */
    private OrtEnvironment ortEnvironment;

    // 测试用主方法
    public static void main(String[] args) {
        System.out.println(BigDecimal.valueOf(1));
        System.out.println(BigDecimal.valueOf(1.0));
        System.out.println(BigDecimal.valueOf(1.1));
        System.out.println(BigDecimal.valueOf(0));
        System.out.println(BigDecimal.valueOf(0.0));
        StorageProperties storageProperties = new StorageProperties();
        storageProperties.setLocation("");
        OnnxProperties onnxProperties = new OnnxProperties();
        onnxProperties.setDefaultInputSize(640);
        onnxProperties.setDefaultIouThreshold(0.45f);
        onnxProperties.setDefaultConfThreshold(0.4f);
        PredictServiceImpl service = new PredictServiceImpl(onnxProperties, storageProperties);
        service.init();

        try {
            String modelPath = "D:\\King\\Desktop\\model\\pigBest.onnx";
            String imagePath = "D:\\King\\Desktop\\model\\pigTest.jpg";

            DetectResult result = service.detect(modelPath, imagePath);
            log.info("检测完成，检测结果：{}", result);
        } finally {
            service.cleanup();
        }
    }

    @PostConstruct
    public void init() {
        try {
            Loader.load(opencv_core.class);
            // 创建共享的ORT环境
            ortEnvironment = OrtEnvironment.getEnvironment();
            log.info("OpenCV 和 ONNX Runtime 初始化成功");
        } catch (Exception e) {
            log.error("初始化失败", e);
            throw new RuntimeException("初始化失败", e);
        }
    }

    @PreDestroy
    public void cleanup() {
        // 清理所有缓存的会话
        sessionCache.values().forEach(session -> {
            try {
                session.close();
            } catch (Exception e) {
                log.warn("关闭会话失败", e);
            }
        });
        sessionCache.clear();

        if (ortEnvironment != null) {
            try {
                ortEnvironment.close();
            } catch (Exception e) {
                log.warn("关闭ORT环境失败", e);
            }
        }
    }

    /**
     * 获取或创建模型会话（带缓存）
     */
    private OrtSession getOrCreateSession(String modelPath) {
        return sessionCache.computeIfAbsent(modelPath, path -> {
            try {
                OrtSession.SessionOptions options = new OrtSession.SessionOptions();
                // 优化内存使用
                options.setMemoryPatternOptimization(false);
                options.setCPUArenaAllocator(false);
                return ortEnvironment.createSession(path, options);
            } catch (OrtException e) {
                throw new RuntimeException("创建会话失败: " + path, e);
            }
        });
    }

    /**
     * 执行目标检测 - 内存优化版本
     */
    public DetectResult detect(String modelPath, String imagePath) {
        // 模型全路径
        modelPath = storageProperties.getLocation() + modelPath;
        // 图片全路径
        imagePath = storageProperties.getLocation() + imagePath;
        // 实际输出图片路径
        String outputPath = imagePath.substring(0, imagePath.lastIndexOf(".")) +
                "_result" + imagePath.substring(imagePath.lastIndexOf("."));
        // 执行目标检测
        List<float[]> detections = detectOptimized(modelPath, imagePath, outputPath,
                properties.getDefaultConfThreshold(), properties.getDefaultIouThreshold());
        // 返回的结果需要移除storageProperties.getLocation()部分
        return DetectResult.builder().imgPath(outputPath.substring(storageProperties.getLocation().length())).detections(detections).build();
    }

    /**
     * 将Mat转换为模型输入数据 - 内存优化版本
     */
    private float[] matToModelInput(Mat floatMat) {
        FloatIndexer indexer = null;
        try {
            indexer = floatMat.createIndexer();
            int size = properties.getDefaultInputSize();
            float[] chw = new float[3 * size * size];

            // 直接转换为CHW格式，避免中间数组
            int cStride = size * size;
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float r = indexer.get(y, x, 0);
                    float g = indexer.get(y, x, 1);
                    float b = indexer.get(y, x, 2);

                    int idx = y * size + x;
                    chw[idx] = r;                    // R channel
                    chw[cStride + idx] = g;          // G channel
                    chw[2 * cStride + idx] = b;      // B channel
                }
            }
            return chw;
        } finally {
            safeRelease(indexer);
        }
    }

    /**
     * 优化的后处理方法
     */
    private List<float[]> postprocessOptimized(float[][] preds, int imgW, int imgH, int inputSize,
                                               float confThreshold, float iouThreshold) {
        List<float[]> boxes = new ArrayList<>();
        float scaleX = (float) imgW / inputSize;
        float scaleY = (float) imgH / inputSize;

        // 第一次过滤：置信度筛选
        for (float[] pred : preds) {
            float objConf = pred[4];
            if (objConf < confThreshold) continue;

            int cls = argmax(Arrays.copyOfRange(pred, 5, pred.length));
            float clsConf = pred[5 + cls];
            float conf = objConf * clsConf;
            if (conf < confThreshold) continue;

            // 坐标转换
            float cx = pred[0] * scaleX;
            float cy = pred[1] * scaleY;
            float w = pred[2] * scaleX;
            float h = pred[3] * scaleY;

            float x1 = Math.max(0, Math.min(imgW - 1, cx - w / 2));
            float y1 = Math.max(0, Math.min(imgH - 1, cy - h / 2));
            float x2 = Math.max(0, Math.min(imgW - 1, cx + w / 2));
            float y2 = Math.max(0, Math.min(imgH - 1, cy + h / 2));

            boxes.add(new float[]{x1, y1, x2, y2, conf, cls});
        }

        log.debug("置信度过滤后检测框数量: {}", boxes.size());

        // NMS - 优化版本
        return performNMS(boxes, iouThreshold);
    }

    /**
     * 优化的NMS算法
     */
    private List<float[]> performNMS(List<float[]> boxes, float iouThreshold) {
        if (boxes.isEmpty()) return boxes;

        // 按置信度排序
        boxes.sort((a, b) -> Float.compare(b[4], a[4]));

        List<float[]> keep = new ArrayList<>();
        boolean[] suppressed = new boolean[boxes.size()];

        for (int i = 0; i < boxes.size(); i++) {
            if (suppressed[i]) continue;

            float[] currentBox = boxes.get(i);
            keep.add(currentBox);

            // 标记重叠的框为抑制状态
            for (int j = i + 1; j < boxes.size(); j++) {
                if (suppressed[j]) continue;

                if (calculateIoU(currentBox, boxes.get(j)) > iouThreshold) {
                    suppressed[j] = true;
                }
            }
        }

        log.debug("NMS后检测框数量: {}", keep.size());
        return keep;
    }

    /**
     * 绘制检测结果
     */
    private void drawDetections(Mat img, List<float[]> detections) {
        for (float[] det : detections) {
            int x1 = (int) det[0];
            int y1 = (int) det[1];
            int x2 = (int) det[2];
            int y2 = (int) det[3];
            float conf = det[4];
            int cls = (int) det[5];

            // 绘制矩形框
            opencv_imgproc.rectangle(img, new Point(x1, y1), new Point(x2, y2),
                    new Scalar(0, 0, 255, 0), 2, 0, 0);

            // 添加标签
            opencv_imgproc.putText(img,
                    String.format("cls:%d conf:%.2f", cls, conf),
                    new Point(x1, Math.max(10, y1 - 5)),
                    opencv_imgproc.FONT_HERSHEY_SIMPLEX,
                    0.5,
                    new Scalar(0, 255, 0, 0),
                    1, 0, false);
        }
    }

    /**
     * 计算IoU - 内联优化
     */
    private float calculateIoU(float[] a, float[] b) {
        float x1 = Math.max(a[0], b[0]);
        float y1 = Math.max(a[1], b[1]);
        float x2 = Math.min(a[2], b[2]);
        float y2 = Math.min(a[3], b[3]);

        if (x1 >= x2 || y1 >= y2) return 0.0f;

        float intersection = (x2 - x1) * (y2 - y1);
        float areaA = (a[2] - a[0]) * (a[3] - a[1]);
        float areaB = (b[2] - b[0]) * (b[3] - b[1]);

        return intersection / (areaA + areaB - intersection);
    }

    /**
     * 获取数组最大值索引
     */
    private int argmax(float[] arr) {
        int maxIdx = 0;
        float maxVal = arr[0];
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > maxVal) {
                maxVal = arr[i];
                maxIdx = i;
            }
        }
        return maxIdx;
    }

    /**
     * 安全释放资源的工具方法
     */
    private void safeRelease(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception e) {
                log.debug("资源释放警告", e);
            }
        }
    }

    private void safeRelease(Mat mat) {
        if (mat != null && !mat.isNull()) {
            try {
                mat.release();
            } catch (Exception e) {
                log.debug("Mat释放警告", e);
            }
        }
    }

    private void safeRelease(FloatIndexer indexer) {
        if (indexer != null) {
            try {
                indexer.release();
            } catch (Exception e) {
                log.debug("FloatIndexer释放警告", e);
            }
        }
    }

    /**
     * 内存优化的检测方法
     */
    private List<float[]> detectOptimized(String modelPath, String imagePath, String outputPath,
                                          float confThreshold, float iouThreshold) {
        log.info("开始执行目标检测 - 模型: {}, 图像: {}", modelPath, imagePath);

        // 使用局部变量确保资源能被及时释放
        Mat originalImg = null;
        Mat resizedImg = null;
        Mat floatImg = null;
        FloatIndexer indexer = null;
        OnnxTensor inputTensor = null;

        try {
            // 获取或创建会话
            OrtSession session = getOrCreateSession(modelPath);

            // 1. 读取图片
            originalImg = opencv_imgcodecs.imread(imagePath);
            if (originalImg == null || originalImg.empty()) {
                throw new ServiceException("读取图片失败: " + imagePath);
            }

            int imgWidth = originalImg.cols();
            int imgHeight = originalImg.rows();
            log.info("原图大小: {}x{}", imgWidth, imgHeight);

            // 2. 图像预处理 - 分步骤处理以减少内存峰值
            resizedImg = new Mat();
            opencv_imgproc.resize(originalImg, resizedImg, new Size(properties.getDefaultInputSize(), properties.getDefaultInputSize()));

            floatImg = new Mat();
            resizedImg.convertTo(floatImg, opencv_core.CV_32F, 1.0 / 255.0, 0.0);
            opencv_imgproc.cvtColor(floatImg, floatImg, opencv_imgproc.COLOR_BGR2RGB);

            // 3. 转换为模型输入格式
            float[] inputData = matToModelInput(floatImg);

            // 4. 创建输入张量
            inputTensor = OnnxTensor.createTensor(ortEnvironment,
                    FloatBuffer.wrap(inputData),
                    new long[]{1, 3, properties.getDefaultInputSize(), properties.getDefaultInputSize()});

            // 5. 模型推理
            try (OrtSession.Result result = session.run(Collections.singletonMap("images", inputTensor))) {
                OnnxValue outputValue = result.get(0);
                OnnxTensor outputTensor = (OnnxTensor) outputValue;
                long[] shape = outputTensor.getInfo().getShape();
                log.info("模型输出维度: {}", Arrays.toString(shape));
                float[][][] output = (float[][][]) result.get(0).getValue();
                log.info("模型输出维度: [1,{},{}]", output[0].length, output[0][0].length);

                // 6. 后处理
                List<float[]> detections = postprocessOptimized(output[0], imgWidth, imgHeight,
                        properties.getDefaultInputSize(), confThreshold, iouThreshold);
                log.info("最终检测框数量: {}", detections.size());

                // 7. 绘制结果
                drawDetections(originalImg, detections);

                // 8. 保存结果
                if (outputPath != null && !outputPath.trim().isEmpty()) {
                    opencv_imgcodecs.imwrite(outputPath, originalImg);
                    log.info("检测完成，结果已保存到：{}", outputPath);
                }

                return detections;
            }

        } catch (Exception e) {
            log.error("检测过程中发生错误", e);
            throw new ServiceException("检测失败", e);
        } finally {
            // 确保所有资源都被释放
            safeRelease(indexer);
            safeRelease(originalImg);
            safeRelease(resizedImg);
            safeRelease(floatImg);
            safeRelease(inputTensor);

            // 建议垃圾回收
            System.gc();
        }
    }
}