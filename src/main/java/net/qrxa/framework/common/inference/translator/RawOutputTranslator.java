package net.qrxa.framework.common.inference.translator;

import ai.djl.modality.cv.Image;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDList;
import ai.djl.ndarray.NDManager;
import ai.djl.translate.Batchifier;
import ai.djl.translate.Translator;
import ai.djl.translate.TranslatorContext;
import lombok.extern.slf4j.Slf4j;

/**
 * 原始输出翻译器
 * 不进行特殊后处理，返回原始的 NDList 转换后的浮点数组
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Slf4j
public class RawOutputTranslator implements Translator<Image, float[]> {

    private final int inputWidth;
    private final int inputHeight;

    public RawOutputTranslator(int inputWidth, int inputHeight) {
        this.inputWidth = inputWidth;
        this.inputHeight = inputHeight;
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

                // 归一化到 [0, 1] 并按 NCHW 格式存储
                data[0 * inputHeight * inputWidth + y * inputWidth + x] = r / 255.0f;
                data[1 * inputHeight * inputWidth + y * inputWidth + x] = g / 255.0f;
                data[2 * inputHeight * inputWidth + y * inputWidth + x] = b / 255.0f;
            }
        }

        // 直接创建正确 shape 的 NDArray，避免任何转换操作
        NDArray array = manager.create(data, new ai.djl.ndarray.types.Shape(1, channels, inputHeight, inputWidth));

        return new NDList(array);
    }

    @Override
    public float[] processOutput(TranslatorContext ctx, NDList list) {
        // 返回原始输出的浮点数组
        NDArray output = list.singletonOrThrow();
        return output.toFloatArray();
    }

    @Override
    public Batchifier getBatchifier() {
        return null;
    }
}
