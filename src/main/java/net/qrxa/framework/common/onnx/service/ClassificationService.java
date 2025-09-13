package net.qrxa.framework.common.onnx.service;

import net.qrxa.framework.common.onnx.entity.ModelResult;

import java.util.List;

/**
 * 图像分类服务接口
 *
 * <p>提供基于ONNX模型的图像分类功能，支持多种图像格式的分类识别。</p>
 *
 * @author wangjian
 * @version 1.0
 * @date 2025/9/13
 */
public interface ClassificationService {

    /**
     * 执行图像分类
     *
     * <p>使用指定的ONNX模型对图像进行分类识别，返回Top-K分类结果。</p>
     *
     * @param modelPath ONNX模型文件路径（相对路径）
     * @param imagePath 图片路径（相对路径）
     * @return 分类结果，包含图片路径和分类结果列表
     * @throws IllegalArgumentException 如果模型路径或图片路径为空
     * @throws RuntimeException         如果模型加载或推理过程中发生错误
     */
    ModelResult<List<ModelResult.ClassScore>> classify(String modelPath, String imagePath);

}