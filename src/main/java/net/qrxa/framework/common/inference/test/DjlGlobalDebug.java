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
 * 覆盖所有 TranslatorType: RAW, YOLO_V5, YOLO_V8, YOLO_V11, CLASSIFICATION
 */
public class DjlGlobalDebug {

    // ================== 🛠️ 配置区域 ==================

    // 基础路径
    private static final String BASE_PATH = "D:\\King\\Desktop\\APP测试图\\";

    // 文件名 (请确保这些文件在 BASE_PATH 下)
    private static final String MODEL_NAME = "dense.onnx";
    private static final String IMAGE_NAME = "Sheep_Coccidia_Ebakuensis10.jpg";

    // 🚨 切换测试模式：修改这里！
    // 选项: RAW, CLASSIFICATION, YOLO_V5, YOLO_V8, YOLO_V11
    private static final TranslatorType CURRENT_TEST = TranslatorType.CLASSIFICATION;

    // 输入尺寸建议: 分类=224, YOLO=640
    private static final int INPUT_SIZE = 224;

    // ===============================================

    public static void main(String[] args) {
        System.out.println("🚀 开始运行本地测试");
        System.out.println("📂 基础路径: " + BASE_PATH);
        System.out.println("🧪 当前模式: " + CURRENT_TEST);
        System.out.println("📏 输入尺寸: " + INPUT_SIZE);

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

    // ================= 1. 图像分类测试 (CLASSIFICATION) =================
    public static void testClassification(String modelPath, String imgPath, int size) throws Exception {
        System.out.println("\n--- 正在执行 [图像分类] 测试 ---");
        checkFiles(modelPath, imgPath);

        Image img = ImageFactory.getInstance().fromFile(Paths.get(imgPath));

        // 模拟生成标签 (建议替换为真实的 labels 读取逻辑)
        List<String> labels = IntStream.range(0, 1000).mapToObj(i -> "Class_" + i).collect(Collectors.toList());

        // ✅ 关键修复：加入 ImageNet 标准归一化参数
        // 绝大多数分类模型都需要这个，否则概率会乱
        float[] mean = {0.485f, 0.456f, 0.406f};
        float[] std = {0.229f, 0.224f, 0.225f};

        Translator<Image, Classifications> translator = new ClassificationTranslator(
                size, size,
                labels,
                mean, // 加入均值
                std,  // 加入方差
                true  // applySoftmax: ONNX分类模型输出通常是logits，需要Softmax转概率
        );

        Criteria<Image, Classifications> criteria = Criteria.builder()
                .setTypes(Image.class, Classifications.class)
                .optModelPath(Paths.get(modelPath))
                .optEngine("OnnxRuntime")
                .optTranslator(translator)
                .build();

        try (ZooModel<Image, Classifications> model = criteria.loadModel();
             Predictor<Image, Classifications> predictor = model.newPredictor()) {

            System.out.println("⏳ 模型加载成功: " + model.getName());
            Classifications result = predictor.predict(img);

            System.out.println("\n✅ 推理结果 (Top 5):");
            System.out.println("--------------------------------");
            for (Classifications.Classification item : result.topK(5)) {
                System.out.printf("👉 %-10s : %.2f%%%n", item.getClassName(), item.getProbability() * 100);
            }
            System.out.println("--------------------------------");
        }
    }

    // ================= 2. YOLO 通用测试 (V5 / V8 / V11) =================
    public static void testYolo(String modelPath, String imgPath, int size, TranslatorType type) throws Exception {
        System.out.println("\n--- 正在执行 [" + type + "] 测试 ---");
        checkFiles(modelPath, imgPath);

        Image img = ImageFactory.getInstance().fromFile(Paths.get(imgPath));

        // YOLO 类别 (如果没有 classes.txt，Translator 会自动生成 class_0, class_1...)
        List<String> labels = new ArrayList<>();

        Translator<Image, DetectedObjects> translator = new YoloV8Translator(
                size, size,
                0.25f, // 置信度阈值
                0.45f, // NMS 阈值
                labels,
                type   // 传入具体的 YOLO 版本
        );

        Criteria<Image, DetectedObjects> criteria = Criteria.builder()
                .setTypes(Image.class, DetectedObjects.class)
                .optModelPath(Paths.get(modelPath))
                .optEngine("OnnxRuntime")
                .optTranslator(translator)
                .build();

        try (ZooModel<Image, DetectedObjects> model = criteria.loadModel();
             Predictor<Image, DetectedObjects> predictor = model.newPredictor()) {

            System.out.println("⏳ 模型加载成功: " + model.getName());
            DetectedObjects result = predictor.predict(img);

            int count = result.getNumberOfObjects();
            System.out.println("\n✅ 检测到 " + count + " 个目标:");
            System.out.println("--------------------------------");

            if (count == 0) {
                System.out.println("⚠️ 未检测到目标。可能原因：");
                System.out.println("   1. 预处理缩放变形 (需要Letterbox)");
                System.out.println("   2. 模型输入尺寸不匹配 (当前: " + size + ")");
                System.out.println("   3. 实际上这是一个分类模型而不是检测模型");
            }

            for (DetectedObjects.DetectedObject item : result.<DetectedObjects.DetectedObject>items()) {
                System.out.printf("🎯 [%-10s] Conf: %.2f%% Box: [x=%.1f, y=%.1f, w=%.1f, h=%.1f]%n",
                        item.getClassName(),
                        item.getProbability() * 100,
                        item.getBoundingBox().getBounds().getX(),
                        item.getBoundingBox().getBounds().getY(),
                        item.getBoundingBox().getBounds().getWidth(),
                        item.getBoundingBox().getBounds().getHeight());
            }
            System.out.println("--------------------------------");
        }
    }

    // ================= 3. 原始输出测试 (RAW) =================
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

            System.out.println("⏳ 模型加载成功: " + model.getName());
            float[] result = predictor.predict(img);

            System.out.println("\n✅ 推理成功!");
            System.out.println("--------------------------------");
            System.out.println("输出数组长度: " + result.length);
            System.out.println("前 10 个数值: " + Arrays.toString(Arrays.copyOf(result, Math.min(result.length, 10))));

            float max = Float.NEGATIVE_INFINITY;
            float min = Float.POSITIVE_INFINITY;
            for (float v : result) {
                if (v > max) max = v;
                if (v < min) min = v;
            }
            System.out.printf("数值范围: Min=%.4f, Max=%.4f%n", min, max);
            System.out.println("--------------------------------");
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