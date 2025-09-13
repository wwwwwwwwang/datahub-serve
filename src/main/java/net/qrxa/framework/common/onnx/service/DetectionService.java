package net.qrxa.framework.common.onnx.service;

import net.qrxa.framework.common.onnx.entity.ModelResult;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 目标检测服务接口
 *
 * <p>提供基于ONNX模型的目标检测功能，支持多种图像格式的物体检测和定位。</p>
 *
 * @author wangjian
 * @date 2025/9/8
 * @version 1.0
 */
@Service
public interface DetectionService {

    /**
     * 执行目标检测
     *
     * <p>使用指定的ONNX模型对图像进行目标检测，识别图像中的物体位置和类别。</p>
     *
     * @param modelPath ONNX模型文件路径（相对路径）
     * @param imagePath 图片路径（相对路径）
     * @return 检测结果，包含图片路径和检测框列表
     * @throws IllegalArgumentException 如果模型路径或图片路径为空
     * @throws RuntimeException 如果模型加载或推理过程中发生错误
     */
    ModelResult<List<float[]>> detect(String modelPath, String imagePath);

}