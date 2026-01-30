package net.qrxa.framework.common.inference.service;

import net.qrxa.framework.common.inference.entity.InferenceResult;
import net.qrxa.model.entity.Model;

/**
 * 模型推理服务接口
 * 提供统一的模型推理入口
 *
 * @author wangjian
 * @date 2026/01/30
 */
public interface ModelInferenceService {

    /**
     * 通用推理方法
     * 根据模型配置的 translatorType 自动选择处理方式
     *
     * @param model     模型实体
     * @param imagePath 图片路径 (相对路径)
     * @return 推理结果
     */
    InferenceResult<?> predict(Model model, String imagePath);

    /**
     * 目标检测
     *
     * @param model     模型实体
     * @param imagePath 图片路径 (相对路径)
     * @return 检测结果
     */
    InferenceResult<?> detectObjects(Model model, String imagePath);

    /**
     * 图像分类
     *
     * @param model     模型实体
     * @param imagePath 图片路径 (相对路径)
     * @return 分类结果
     */
    InferenceResult<?> classifyImage(Model model, String imagePath);

    /**
     * 清除指定模型的缓存
     *
     * @param model 模型实体
     */
    void evictModelCache(Model model);

    /**
     * 获取缓存统计信息
     *
     * @return 缓存统计
     */
    String getCacheStats();
}
