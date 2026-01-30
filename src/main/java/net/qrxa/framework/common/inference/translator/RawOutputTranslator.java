package net.qrxa.framework.common.inference.translator;

import ai.djl.modality.cv.Image;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDList;
import ai.djl.ndarray.NDManager;
import ai.djl.ndarray.types.DataType;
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

        // 转换为 NDArray
        NDArray array = input.toNDArray(manager, Image.Flag.COLOR);

        // 归一化到 [0, 1]
        array = array.div(255.0f);

        // 调整维度 HWC -> CHW
        array = array.transpose(2, 0, 1);

        // 添加 batch 维度
        array = array.expandDims(0);

        // 转换为 float32
        array = array.toType(DataType.FLOAT32, false);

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
