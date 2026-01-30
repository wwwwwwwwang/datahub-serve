package net.qrxa.framework.common.inference.translator;

import ai.djl.modality.Classifications;
import ai.djl.modality.cv.Image;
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
 * 自定义图像分类翻译器
 * 使用纯 Java 进行预处理，避免 ONNX Runtime 不兼容的操作
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Slf4j
public class ClassificationTranslator implements Translator<Image, Classifications> {

    private final int inputWidth;
    private final int inputHeight;
    private final List<String> classLabels;
    private final float[] mean;
    private final float[] std;
    private final boolean applySoftmax;

    public ClassificationTranslator(int inputWidth, int inputHeight, List<String> classLabels,
            float[] mean, float[] std, boolean applySoftmax) {
        this.inputWidth = inputWidth;
        this.inputHeight = inputHeight;
        this.classLabels = classLabels != null ? classLabels : new ArrayList<>();
        this.mean = mean != null && mean.length == 3 ? mean : new float[] { 0f, 0f, 0f };
        this.std = std != null && std.length == 3 ? std : new float[] { 1f, 1f, 1f };
        this.applySoftmax = applySoftmax;
    }

    @Override
    public NDList processInput(TranslatorContext ctx, Image input) {
        NDManager manager = ctx.getNDManager();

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

                // 归一化到 [0, 1]，然后应用 mean/std 标准化
                float rNorm = (r / 255.0f - mean[0]) / std[0];
                float gNorm = (g / 255.0f - mean[1]) / std[1];
                float bNorm = (b / 255.0f - mean[2]) / std[2];

                // 按 NCHW 格式存储
                data[0 * inputHeight * inputWidth + y * inputWidth + x] = rNorm;
                data[1 * inputHeight * inputWidth + y * inputWidth + x] = gNorm;
                data[2 * inputHeight * inputWidth + y * inputWidth + x] = bNorm;
            }
        }

        // 直接创建正确 shape 的 NDArray
        NDArray array = manager.create(data, new ai.djl.ndarray.types.Shape(1, channels, inputHeight, inputWidth));

        return new NDList(array);
    }

    @Override
    public Classifications processOutput(TranslatorContext ctx, NDList list) {
        NDArray output = list.singletonOrThrow();
        float[] scores = output.toFloatArray();

        // 应用 Softmax（如果需要）
        if (applySoftmax) {
            scores = softmax(scores);
        }

        // 构建类别列表
        List<String> labels = new ArrayList<>();
        List<Double> probabilities = new ArrayList<>();

        for (int i = 0; i < scores.length; i++) {
            String label = i < classLabels.size() ? classLabels.get(i) : "class_" + i;
            labels.add(label);
            probabilities.add((double) scores[i]);
        }

        return new Classifications(labels, probabilities);
    }

    /**
     * 纯 Java 实现的 Softmax
     */
    private float[] softmax(float[] input) {
        float max = Float.NEGATIVE_INFINITY;
        for (float v : input) {
            if (v > max)
                max = v;
        }

        float sum = 0;
        float[] exp = new float[input.length];
        for (int i = 0; i < input.length; i++) {
            exp[i] = (float) Math.exp(input[i] - max);
            sum += exp[i];
        }

        for (int i = 0; i < exp.length; i++) {
            exp[i] /= sum;
        }

        return exp;
    }

    @Override
    public Batchifier getBatchifier() {
        return null;
    }
}
