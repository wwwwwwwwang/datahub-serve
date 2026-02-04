package net.qrxa.framework.common.inference.manager;

import ai.djl.MalformedModelException;
import ai.djl.inference.Predictor;
import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.output.DetectedObjects;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ModelNotFoundException;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.translate.Translator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.inference.config.InferenceProperties;
import net.qrxa.framework.common.inference.translator.DynamicTranslatorBuilder;
import net.qrxa.model.entity.Model;

import javax.annotation.PreDestroy;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 模型缓存管理器
 * 负责模型的懒加载、缓存和资源管理
 * 由 InferenceAutoConfiguration 注册为 Bean
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Slf4j
@RequiredArgsConstructor
public class ModelCacheManager {

    private final InferenceProperties properties;

    /**
     * 模型缓存池
     * Key: 模型ID或路径
     * Value: 加载后的 ZooModel
     */
    private final Map<String, ZooModel<Image, ?>> modelCache = new ConcurrentHashMap<>();

    /**
     * Predictor 池
     * Key: 模型ID或路径
     * Value: Predictor 队列
     */
    private final Map<String, BlockingQueue<Predictor<Image, ?>>> predictorPools = new ConcurrentHashMap<>();

    /**
     * 获取或创建模型
     *
     * @param model     模型实体
     * @param modelPath 模型文件绝对路径
     * @return ZooModel
     */
    @SuppressWarnings("unchecked")
    public <O> ZooModel<Image, O> getOrCreateModel(Model model, String modelPath)
            throws ModelNotFoundException, MalformedModelException, IOException {

        String cacheKey = getCacheKey(model);

        return (ZooModel<Image, O>) modelCache.computeIfAbsent(cacheKey, key -> {
            try {
                return loadModel(model, modelPath);
            } catch (Exception e) {
                log.error("加载模型失败: {}", modelPath, e);
                throw new RuntimeException("加载模型失败: " + e.getMessage(), e);
            }
        });
    }

    /**
     * 从池中获取 Predictor
     *
     * @param model     模型实体
     * @param modelPath 模型文件绝对路径
     * @return Predictor
     */
    @SuppressWarnings("unchecked")
    public <O> Predictor<Image, O> borrowPredictor(Model model, String modelPath) throws Exception {
        String cacheKey = getCacheKey(model);

        // 确保模型已加载
        ZooModel<Image, O> zooModel = getOrCreateModel(model, modelPath);

        // 获取或创建 Predictor 池
        BlockingQueue<Predictor<Image, ?>> pool = predictorPools.computeIfAbsent(cacheKey, key -> {
            BlockingQueue<Predictor<Image, ?>> newPool = new ArrayBlockingQueue<>(properties.getPredictorPoolSize());
            // 预热 Predictor 池
            for (int i = 0; i < properties.getPredictorPoolSize(); i++) {
                newPool.offer(zooModel.newPredictor());
            }
            log.info("创建 Predictor 池: key={}, size={}", key, properties.getPredictorPoolSize());
            return newPool;
        });

        // 从池中获取 Predictor
        Predictor<Image, ?> predictor = pool.poll(5, TimeUnit.SECONDS);
        if (predictor == null) {
            log.warn("Predictor 池为空，创建新的 Predictor");
            predictor = zooModel.newPredictor();
        }

        return (Predictor<Image, O>) predictor;
    }

    /**
     * 归还 Predictor 到池中
     */
    public void returnPredictor(Model model, Predictor<Image, ?> predictor) {
        if (predictor == null)
            return;

        String cacheKey = getCacheKey(model);
        BlockingQueue<Predictor<Image, ?>> pool = predictorPools.get(cacheKey);

        if (pool != null && !pool.offer(predictor)) {
            // 池已满，关闭多余的 Predictor
            try {
                predictor.close();
            } catch (Exception e) {
                log.warn("关闭 Predictor 失败", e);
            }
        }
    }

    /**
     * 加载模型
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private ZooModel<Image, ?> loadModel(Model model, String modelPath)
            throws ModelNotFoundException, MalformedModelException, IOException {

        Path path = Paths.get(modelPath);
        if (!Files.exists(path)) {
            throw new IOException("模型文件不存在: " + modelPath);
        }

        // 构建动态翻译器
        Translator translator = DynamicTranslatorBuilder.buildTranslator(model);

        // 构建 Criteria (使用 raw type 避免泛型冲突)
        Criteria criteria = Criteria.builder()
                .setTypes(Image.class, getOutputClass(model))
                .optModelPath(path)
                .optEngine("OnnxRuntime")
                .optTranslator(translator)
                .optOption("interOpNumThreads", String.valueOf(properties.getInferenceThreads()))
                .optOption("intraOpNumThreads", String.valueOf(properties.getInferenceThreads()))
                .build();

        log.info("加载模型: path={}, translator={}", modelPath, model.getTranslatorTypeOrDefault());
        return criteria.loadModel();
    }

    /**
     * 获取输出类型
     */
    private Class<?> getOutputClass(Model model) {
        switch (model.getTranslatorTypeOrDefault()) {
            case YOLO_V5:
            case YOLO_V8:
            case YOLO_V11:
                return DetectedObjects.class;
            case CLASSIFICATION:
                return ai.djl.modality.Classifications.class;
            case RAW:
            default:
                return float[].class;
        }
    }

    /**
     * 获取缓存 Key
     */
    private String getCacheKey(Model model) {
        // 基础Key: ID 或 路径
        String baseKey = model.getId() != null ? String.valueOf(model.getId()) : model.getPath();

        // 如果有动态参数，追加到Key中，确保不同参数的模型使用不同的Translator
        StringBuilder keyBuilder = new StringBuilder(baseKey);

        if (model.getConfThreshold() != null) {
            keyBuilder.append("_conf:").append(model.getConfThreshold());
        }
        if (model.getNmsThreshold() != null) {
            keyBuilder.append("_nms:").append(model.getNmsThreshold());
        }
        // 使用哈希值缩短Key长度，同时保证唯一性
        if (model.getInputMean() != null) {
            keyBuilder.append("_mean:").append(model.getInputMean().hashCode());
        }
        if (model.getInputStd() != null) {
            keyBuilder.append("_std:").append(model.getInputStd().hashCode());
        }

        return keyBuilder.toString();
    }

    /**
     * 清除指定模型的缓存
     */
    public void evict(Model model) {
        String cacheKey = getCacheKey(model);

        // 关闭 Predictor 池
        BlockingQueue<Predictor<Image, ?>> pool = predictorPools.remove(cacheKey);
        if (pool != null) {
            pool.forEach(p -> {
                try {
                    p.close();
                } catch (Exception e) {
                    log.warn("关闭 Predictor 失败", e);
                }
            });
        }

        // 关闭模型
        ZooModel<Image, ?> zooModel = modelCache.remove(cacheKey);
        if (zooModel != null) {
            try {
                zooModel.close();
                log.info("关闭模型: {}", cacheKey);
            } catch (Exception e) {
                log.warn("关闭模型失败", e);
            }
        }
    }

    /**
     * 关闭所有缓存的模型
     */
    @PreDestroy
    public void closeAll() {
        log.info("关闭所有缓存模型, 共 {} 个", modelCache.size());

        // 关闭所有 Predictor 池
        predictorPools.forEach((key, pool) -> {
            pool.forEach(p -> {
                try {
                    p.close();
                } catch (Exception e) {
                    log.warn("关闭 Predictor 失败: {}", key, e);
                }
            });
        });
        predictorPools.clear();

        // 关闭所有模型
        modelCache.forEach((key, model) -> {
            try {
                model.close();
                log.info("关闭模型: {}", key);
            } catch (Exception e) {
                log.warn("关闭模型失败: {}", key, e);
            }
        });
        modelCache.clear();
    }

    /**
     * 获取缓存统计信息
     */
    public String getCacheStats() {
        return String.format("模型缓存: %d, Predictor池: %d",
                modelCache.size(), predictorPools.size());
    }
}
