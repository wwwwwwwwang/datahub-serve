package net.qrxa.framework.common.inference.test;

import ai.djl.inference.Predictor;
import ai.djl.modality.Classifications;
import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.ImageFactory;
import ai.djl.modality.cv.output.DetectedObjects;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.translate.Translator;
import net.qrxa.framework.common.inference.translator.ClassificationTranslator;
import net.qrxa.framework.common.inference.translator.RawOutputTranslator;
import net.qrxa.framework.common.inference.translator.YoloV8Translator;
import net.qrxa.model.enums.TranslatorType;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 全能本地调试工具
 * 支持 RAW, CLASSIFICATION, YOLO_V5, YOLO_V8, YOLO_V11
 */
public class DjlGlobalDebug {

    // ================== 🛠️ 配置区域 ==================

    // 基础路径 (注意 Java 中反斜杠需要转义)
    private static final String BASE_PATH = "D:\\King\\Desktop\\APP测试图\\";

    // 文件名
    private static final String MODEL_NAME = "dense.onnx";
    private static final String IMAGE_NAME = "Sheep_Coccidia_Eahsata10.jpg";

    // 🚨 当前测试模式：请在这里切换！
    // 如果你的 dense.onnx 是分类模型，请保持 CLASSIFICATION
    // 如果是检测模型，请改为 YOLO_V8 或 YOLO_V5
    private static final TranslatorType CURRENT_TEST = TranslatorType.CLASSIFICATION;

    // 输入尺寸 (分类一般224，YOLO一般640)
    private static final int INPUT_SIZE = 224;

    // ===============================================

    public static void main(String[] args) {
        System.out.println("🚀 开始运行本地测试");
        System.out.println("📂 基础路径: " + BASE_PATH);
        System.out.println("🧪 当前模式: " + CURRENT_TEST);

        // 拼接完整路径
        String modelPath = BASE_PATH + MODEL_NAME;
        String imagePath = BASE_PATH + IMAGE_NAME;

        try {
            switch (CURRENT_TEST) {
                case RAW:
                    testRaw(modelPath, imagePath, INPUT_SIZE);
                    break;
                case CLASSIFICATION:
                    testClassification(modelPath, imagePath, INPUT_SIZE);
                    break;
                case YOLO_V5:
                    testYolo(modelPath, imagePath, 640, TranslatorType.YOLO_V5);
                    break;
                case YOLO_V8:
                    testYolo(modelPath, imagePath, 640, TranslatorType.YOLO_V8);
                    break;
                case YOLO_V11:
                    testYolo(modelPath, imagePath, 640, TranslatorType.YOLO_V11);
                    break;
                default:
                    System.err.println("❌ 未知的测试类型: " + CURRENT_TEST);
            }

        } catch (Exception e) {
            System.err.println("\n❌ 测试失败，发生异常:");
            e.printStackTrace();
        }
    }

    // ================= 1. 图像分类测试 =================
    public static void testClassification(String modelPath, String imgPath, int size) throws Exception {
        System.out.println("\n--- 正在执行 [图像分类] 测试 ---");
        checkFiles(modelPath, imgPath);

        Image img = ImageFactory.getInstance().fromFile(Paths.get(imgPath));

        // 模拟生成 1000 个 ImageNet 标签 (或者 12 个自定义标签)
        List<String> labels = IntStream.range(0, 1000).mapToObj(i -> "Class_" + i).collect(Collectors.toList());

        Translator<Image, Classifications> translator = new ClassificationTranslator(
                size, size, labels, null, null, true // applySoftmax
        );

        Criteria<Image, Classifications> criteria = Criteria.builder()
                .setTypes(Image.class, Classifications.class)
                .optModelPath(Paths.get(modelPath))
                .optEngine("OnnxRuntime")
                .optTranslator(translator)
                .build();

        try (ZooModel<Image, Classifications> model = criteria.loadModel();
             Predictor<Image, Classifications> predictor = model.newPredictor()) {

            Classifications result = predictor.predict(img);
            System.out.println("✅ 推理成功! Top 3 结果:");
            for (Classifications.Classification item : result.topK(3)) {
                System.out.printf("   👉 %-10s : %.2f%%%n", item.getClassName(), item.getProbability() * 100);
            }
        }
    }

    // ================= 2. YOLO (V5/V8/V11) 通用测试 =================
    public static void testYolo(String modelPath, String imgPath, int size, TranslatorType type) throws Exception {
        System.out.println("\n--- 正在执行 [" + type + "] 测试 ---");
        checkFiles(modelPath, imgPath);

        Image img = ImageFactory.getInstance().fromFile(Paths.get(imgPath));

        List<String> labels = new ArrayList<>();

        Translator<Image, DetectedObjects> translator = new YoloV8Translator(
                size, size,
                0.25f, 0.45f,
                labels,
                type
        );

        Criteria<Image, DetectedObjects> criteria = Criteria.builder()
                .setTypes(Image.class, DetectedObjects.class)
                .optModelPath(Paths.get(modelPath))
                .optEngine("OnnxRuntime")
                .optTranslator(translator)
                .build();

        try (ZooModel<Image, DetectedObjects> model = criteria.loadModel();
             Predictor<Image, DetectedObjects> predictor = model.newPredictor()) {

            DetectedObjects result = predictor.predict(img);
            System.out.println("✅ 推理成功! 检测到 " + result.getNumberOfObjects() + " 个目标:");

            if (result.getNumberOfObjects() == 0) {
                System.out.println("   ⚠️ 未检测到目标 (可能是阈值过高、输入尺寸不匹配或预处理变形)");
            }

            for (DetectedObjects.DetectedObject item : result.<DetectedObjects.DetectedObject>items()) {
                System.out.printf("   🎯 [%-10s] Conf: %.2f%% Box: %s%n",
                        item.getClassName(),
                        item.getProbability() * 100,
                        item.getBoundingBox().getBounds());
            }
        }
    }

    // ================= 3. 原始输出 (RAW) 测试 =================
    public static void testRaw(String modelPath, String imgPath, int size) throws Exception {
        System.out.println("\n--- 正在执行 [RAW 原始输出] 测试 ---");
        checkFiles(modelPath, imgPath);

        Image img = ImageFactory.getInstance().fromFile(Paths.get(imgPath));

        Translator<Image, float[]> translator = new RawOutputTranslator(size, size);

        Criteria<Image, float[]> criteria = Criteria.builder()
                .setTypes(Image.class, float[].class)
                .optModelPath(Paths.get(modelPath))
                .optEngine("OnnxRuntime")
                .optTranslator(translator)
                .build();

        try (ZooModel<Image, float[]> model = criteria.loadModel();
             Predictor<Image, float[]> predictor = model.newPredictor()) {

            float[] result = predictor.predict(img);
            System.out.println("✅ 推理成功! 输出数组长度: " + result.length);
            System.out.println("   前 10 个数值: " + Arrays.toString(Arrays.copyOf(result, Math.min(result.length, 10))));

            float max = Float.NEGATIVE_INFINITY;
            float min = Float.POSITIVE_INFINITY;
            for (float v : result) {
                if (v > max) max = v;
                if (v < min) min = v;
            }
            System.out.printf("   数值范围: Min=%.4f, Max=%.4f%n", min, max);
        }
    }

    // ================= 辅助方法 =================
    private static void checkFiles(String model, String img) {
        Path mPath = Paths.get(model);
        Path iPath = Paths.get(img);

        if (!Files.exists(mPath)) {
            throw new RuntimeException("❌ 模型文件不存在: " + mPath.toAbsolutePath());
        }
        if (!Files.exists(iPath)) {
            throw new RuntimeException("❌ 图片文件不存在: " + iPath.toAbsolutePath());
        }
    }
}