package net.qrxa.framework.common.onnx.service.Impl;

import ai.onnxruntime.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.onnx.entity.ModelResult;
import net.qrxa.framework.common.onnx.properties.OnnxProperties;
import net.qrxa.framework.common.onnx.service.ClassificationService;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import org.bytedeco.javacpp.Loader;
import org.bytedeco.javacpp.indexer.FloatIndexer;
import org.bytedeco.opencv.global.opencv_core;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Size;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.nio.FloatBuffer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @ClassName ClassificationServiceImpl
 * @Desc YOLOv8分类预测服务 - 内存优化版本
 * @Author wangjian
 * @Date 2025/9/13
 * @Version 1.0
 **/
@Slf4j
@RequiredArgsConstructor
public class ClassificationServiceImpl implements ClassificationService {

    /**
     * 定义类别
     */
    private static final String[] CLASS_NAMES = {"health", "Ecoli", "rotavirus", "coronavirus", "others"};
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

    /**
     * @param args
     */

    // 测试用主方法
    public static void main(String[] args) {
        StorageProperties storageProperties = new StorageProperties();
        storageProperties.setLocation("");

        ClassificationServiceImpl service = new ClassificationServiceImpl(new OnnxProperties(), storageProperties);
        service.init();

        try {
            String modelPath = "D:\\King\\Desktop\\model\\pigBest.onnx";
            String imagePath = "D:\\King\\Desktop\\model\\pigTest6.jpg";

            ModelResult<List<ModelResult.ClassScore>> result = service.classify(modelPath, imagePath);
            log.info("分类完成，分类结果：{}", result);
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
            log.info("分类预测服务 OpenCV 和 ONNX Runtime 初始化成功");
        } catch (Exception e) {
            log.error("分类预测服务初始化失败", e);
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
                log.warn("分类预测服务关闭会话失败", e);
            }
        });
        sessionCache.clear();

        if (Objects.nonNull(ortEnvironment)) {
            try {
                ortEnvironment.close();
            } catch (Exception e) {
                log.warn("分类预测服务关闭ORT环境失败", e);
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
     * 执行图像分类
     */
    @Override
    public ModelResult<List<ModelResult.ClassScore>> classify(String modelPath, String imagePath) {
        // 模型全路径
        modelPath = storageProperties.getLocation() + modelPath;
        // 图片全路径
        imagePath = storageProperties.getLocation() + imagePath;

        // 执行分类
        return classifyOptimized(modelPath, imagePath);
    }

    /**
     * 将Mat转换为模型输入数据 - 内存优化版本（分类模型专用）
     */
    private float[] matToClassificationInput(Mat floatMat, int inputSize) {
        FloatIndexer indexer = null;
        try {
            indexer = floatMat.createIndexer();
            float[] chw = new float[3 * inputSize * inputSize];

            // 直接转换为CHW格式，避免中间数组
            int cStride = inputSize * inputSize;
            for (int y = 0; y < inputSize; y++) {
                for (int x = 0; x < inputSize; x++) {
                    // 注意：分类模型通常期望RGB格式，而检测模型可能不同
                    float r = indexer.get(y, x, 0);
                    float g = indexer.get(y, x, 1);
                    float b = indexer.get(y, x, 2);

                    int idx = y * inputSize + x;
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
     * 应用Softmax函数
     */
    private float[] applySoftmax(float[] logits) {
        float[] result = new float[logits.length];

        // 找到最大值用于数值稳定性
        float max = logits[0];
        for (float logit : logits) {
            if (logit > max) max = logit;
        }

        // 计算指数和
        float sum = 0;
        for (int i = 0; i < logits.length; i++) {
            result[i] = (float) Math.exp(logits[i] - max);
            sum += result[i];
        }

        // 归一化
        for (int i = 0; i < result.length; i++) {
            result[i] /= sum;
        }

        return result;
    }

    /**
     * 获取按概率降序排列结果
     */
    private List<ModelResult.ClassScore> getSortResults(float[] probabilities) {
        List<ModelResult.ClassScore> results = new ArrayList<>();

        for (int i = 0; i < probabilities.length; i++) {
            String className = i < CLASS_NAMES.length ? CLASS_NAMES[i] : "Class_" + i;
            results.add(ModelResult.ClassScore.builder()
                    .className(className)
                    .score(probabilities[i])
                    .index(i)
                    .build());
        }

        // 按概率降序排列
        results.sort((a, b) -> Float.compare(b.getScore(), a.getScore()));

        // 返回前k个结果
        return results;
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
        if (Objects.nonNull(resource)) {
            try {
                resource.close();
            } catch (Exception e) {
                log.debug("分类预测服务资源释放警告", e);
            }
        }
    }

    private void safeRelease(Mat mat) {
        if (Objects.nonNull(mat) && !mat.isNull()) {
            try {
                mat.release();
            } catch (Exception e) {
                log.debug("分类预测服务Mat释放警告", e);
            }
        }
    }

    private void safeRelease(FloatIndexer indexer) {
        if (Objects.nonNull(indexer)) {
            try {
                indexer.release();
            } catch (Exception e) {
                log.debug("分类预测服务FloatIndexer释放警告", e);
            }
        }
    }

    /**
     * 内存优化的分类方法
     */
    private ModelResult<List<ModelResult.ClassScore>> classifyOptimized(String modelPath, String imagePath) {
        log.info("开始执行图像分类 - 模型: {}, 图像: {}", modelPath, imagePath);

        // 使用局部变量确保资源能被及时释放
        Mat originalImg = null;
        Mat resizedImg = null;
        Mat floatImg = null;
        OnnxTensor inputTensor = null;

        try {
            // 获取或创建会话
            OrtSession session = getOrCreateSession(modelPath);

            // 1. 读取图片
            originalImg = opencv_imgcodecs.imread(imagePath);
            if (Objects.isNull(originalImg) || originalImg.empty()) {
                throw new ServiceException("读取图片失败: " + imagePath);
            }

            int imgWidth = originalImg.cols();
            int imgHeight = originalImg.rows();
            log.info("原图大小: {}x{}", imgWidth, imgHeight);

            // 获取分类模型输入尺寸（通常为224x224）
            int inputSize = properties.getDefaultInputSize();

            // 2. 图像预处理 - 分步骤处理以减少内存峰值
            resizedImg = new Mat();
            opencv_imgproc.resize(originalImg, resizedImg, new Size(inputSize, inputSize));

            floatImg = new Mat();
            resizedImg.convertTo(floatImg, opencv_core.CV_32F, 1.0 / 255.0, 0.0);
            // 分类模型通常需要RGB格式
            opencv_imgproc.cvtColor(floatImg, floatImg, opencv_imgproc.COLOR_BGR2RGB);

            // 3. 转换为模型输入格式
            float[] inputData = matToClassificationInput(floatImg, inputSize);

            // 4. 创建输入张量
            inputTensor = OnnxTensor.createTensor(ortEnvironment,
                    FloatBuffer.wrap(inputData),
                    new long[]{1, 3, inputSize, inputSize});

            // 5. 模型推理
            String inputName = session.getInputNames().iterator().next();
            try (OrtSession.Result result = session.run(Collections.singletonMap(inputName, inputTensor))) {
                OnnxValue outputValue = result.get(0);
                OnnxTensor outputTensor = (OnnxTensor) outputValue;
                long[] shape = outputTensor.getInfo().getShape();
                log.info("模型输出维度: {}", Arrays.toString(shape));

                // 获取输出数据
                float[][] output = (float[][]) result.get(0).getValue();
                float[] logits = output[0]; // 分类模型输出为 [batch_size, num_classes]
                log.info("分类输出维度: [1, {}]", logits.length);

                // 6. 后处理 - 应用Softmax
                float[] probabilities = applySoftmax(logits);

                // 7. 找到最高概率的类别
                int maxIndex = argmax(probabilities);
                float maxProb = probabilities[maxIndex];
                String predictedClass = maxIndex < CLASS_NAMES.length ?
                        CLASS_NAMES[maxIndex] : "Unknown_" + maxIndex;

                // 8. 创建Top-K结果（默认Top-3）
                List<ModelResult.ClassScore> topKResults = getSortResults(probabilities);

                log.info("分类完成 - 预测类别: {}, 置信度: {:.4f}", predictedClass, maxProb);

                // 9. 构建结果
                return ModelResult.forClassification(topKResults);
            }

        } catch (Exception e) {
            log.error("分类过程中发生错误", e);
            throw new ServiceException("分类失败", e);
        } finally {
            // 确保所有资源都被释放
            safeRelease(originalImg);
            safeRelease(resizedImg);
            safeRelease(floatImg);
            safeRelease(inputTensor);

            // 建议垃圾回收
            System.gc();
        }
    }
}