package net.qrxa.framework.common.onnx.service;

import net.qrxa.framework.common.onnx.entity.DetectResult;
import org.springframework.stereotype.Service;

/**
 * @ClassName PredictService
 * @Desc 模型预测服务 - 内存优化版本
 * @Author wangjian
 * @Date 2025/9/8 11:46
 * @Version 1.0
 **/
@Service
public interface PredictService {

    /**
     * 执行目标检测 - 内存优化版本
     */
    DetectResult detect(String modelPath, String imagePath);

}