package net.qrxa.framework.common.inference.translator;

import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.transform.Normalize;
import ai.djl.modality.cv.transform.Resize;
import ai.djl.modality.cv.transform.ToTensor;
import ai.djl.modality.cv.translator.ImageClassificationTranslator;
import ai.djl.translate.Pipeline;
import ai.djl.translate.Translator;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.model.entity.Model;
import net.qrxa.model.enums.TranslatorType;

import java.util.List;

/**
 * 动态翻译器构建器
 * 根据模型配置动态构建预处理和后处理管道
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Slf4j
public class DynamicTranslatorBuilder {

    /**
     * ImageNet 标准归一化参数
     */
    private static final float[] IMAGENET_MEAN = { 0.485f, 0.456f, 0.406f };
    private static final float[] IMAGENET_STD = { 0.229f, 0.224f, 0.225f };

    /**
     * 根据模型配置构建翻译器
     *
     * @param model 模型实体
     * @return 构建好的翻译器
     */
    @SuppressWarnings("unchecked")
    public static <I, O> Translator<I, O> buildTranslator(Model model) {
        TranslatorType type = model.getTranslatorTypeOrDefault();

        switch (type) {
            case CLASSIFICATION:
                return (Translator<I, O>) buildClassificationTranslator(model);
            case YOLO_V5:
            case YOLO_V8:
                return (Translator<I, O>) buildYoloTranslator(model);
            case RAW:
            default:
                return (Translator<I, O>) buildRawTranslator(model);
        }
    }

    /**
     * 构建分类翻译器
     */
    private static Translator<Image, ?> buildClassificationTranslator(Model model) {
        int width = model.getInputWidthOrDefault();
        int height = model.getInputHeightOrDefault();

        // 构建预处理管道
        Pipeline pipeline = buildPreprocessPipeline(model, width, height);

        // 获取类别标签
        List<String> classLabels = model.parseClassLabels();

        ImageClassificationTranslator.Builder builder = ImageClassificationTranslator.builder()
                .setPipeline(pipeline)
                .optApplySoftmax(true);

        // 如果有类别标签，设置同义词映射
        if (!classLabels.isEmpty()) {
            builder.optSynset(classLabels);
        }

        log.info("构建分类翻译器: inputSize={}x{}, classes={}", width, height, classLabels.size());
        return builder.build();
    }

    /**
     * 构建 YOLO 目标检测翻译器
     */
    private static Translator<Image, ?> buildYoloTranslator(Model model) {
        int width = model.getInputWidthOrDefault();
        int height = model.getInputHeightOrDefault();
        float confThreshold = model.getConfThresholdOrDefault();
        float nmsThreshold = model.getNmsThresholdOrDefault();
        List<String> classLabels = model.parseClassLabels();

        log.info("构建YOLO翻译器: inputSize={}x{}, conf={}, nms={}, classes={}",
                width, height, confThreshold, nmsThreshold, classLabels.size());

        // 使用自定义的 YOLO 翻译器
        return new YoloV8Translator(
                width,
                height,
                confThreshold,
                nmsThreshold,
                classLabels);
    }

    /**
     * 构建原始输出翻译器
     */
    private static Translator<Image, ?> buildRawTranslator(Model model) {
        int width = model.getInputWidthOrDefault();
        int height = model.getInputHeightOrDefault();

        log.info("构建原始翻译器: inputSize={}x{}", width, height);

        return new RawOutputTranslator(width, height);
    }

    /**
     * 构建预处理管道
     * 根据模型配置动态添加 Resize、Normalize、ToTensor
     */
    public static Pipeline buildPreprocessPipeline(Model model, int width, int height) {
        Pipeline pipeline = new Pipeline();

        // 1. Resize
        pipeline.add(new Resize(width, height));

        // 2. ToTensor (转换为 [0,1] 范围)
        pipeline.add(new ToTensor());

        // 3. Normalize (如果配置了归一化参数)
        float[] mean = model.parseMeanArray();
        float[] std = model.parseStdArray();

        if (mean != null && std != null && mean.length == 3 && std.length == 3) {
            pipeline.add(new Normalize(mean, std));
            log.debug("添加归一化: mean={}, std={}", mean, std);
        }

        return pipeline;
    }

    /**
     * 构建带有 ImageNet 标准归一化的预处理管道
     */
    public static Pipeline buildImageNetPipeline(int width, int height) {
        Pipeline pipeline = new Pipeline();
        pipeline.add(new Resize(width, height));
        pipeline.add(new ToTensor());
        pipeline.add(new Normalize(IMAGENET_MEAN, IMAGENET_STD));
        return pipeline;
    }
}
