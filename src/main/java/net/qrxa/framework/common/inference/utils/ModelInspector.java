package net.qrxa.framework.common.inference.utils;

import ai.djl.Model;
import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.output.DetectedObjects;
import ai.djl.ndarray.types.Shape;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import ai.djl.util.PairList;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.model.enums.TranslatorType;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 模型检测工具类
 * 用于解析 ONNX 模型结构，提取输入输出形状等元数据
 *
 * @author wangjian
 * @date 2026/01/31
 */
@Slf4j
public class ModelInspector {

    @Data
    @AllArgsConstructor
    public static class InspectionResult {
        private int width;
        private int height;
        private int classCount;
        private TranslatorType type;
        private String inputShape;
        private String outputShape;
        private List<String> warnings;
    }

    /**
     * 解析模型文件
     *
     * @param modelPath 模型绝对路径
     * @return 解析结果
     */
    public static InspectionResult inspect(String modelPath) {
        Path path = Paths.get(modelPath);
        List<String> warnings = new ArrayList<>();

        // 使用通用 Criteria 加载模型结构，不加载具体 Translator
        Criteria<Image, DetectedObjects> criteria = Criteria.builder()
                .setTypes(Image.class, DetectedObjects.class)
                .optModelPath(path)
                .optEngine("OnnxRuntime") // 强制使用 OnnxRuntime
                .build();

        try (ZooModel<Image, DetectedObjects> model = criteria.loadModel()) {
            Model underlyingModel = model.getWrappedModel(); // 获取底层 NDList 模型

            // 1. 分析输入层
            // YOLOv8 通常输入: images [1, 3, 640, 640]
            Shape inputShape = null;
            int width = 640;
            int height = 640;

            try {
                // 尝试获取输入 Schema
                PairList<String, Shape> inputShapes = underlyingModel.describeInput();
                if (inputShapes != null && !inputShapes.isEmpty()) {
                    inputShape = inputShapes.get(0).getValue();
                    // Shape: [batch, channel, height, width]
                    if (inputShape.dimension() == 4) {
                        height = (int) inputShape.get(2);
                        width = (int) inputShape.get(3);
                    }
                }
            } catch (Exception e) {
                warnings.add("无法获取输入层形状，使用默认值 640x640: " + e.getMessage());
            }

            // 2. 分析输出层
            // YOLOv8 通常输出: output0 [1, 84, 8400]
            Shape outputShape = null;
            int classCount = 0;
            TranslatorType type = TranslatorType.RAW;

            try {
                PairList<String, Shape> outputShapes = underlyingModel.describeOutput();
                if (outputShapes != null && !outputShapes.isEmpty()) {
                    outputShape = outputShapes.get(0).getValue();
                    long[] shapeArr = outputShape.getShape();
                    
                    // 判断是否为 YOLOv8 格式: [batch, channels, anchors] -> [1, 84, 8400]
                    // 或者 [batch, anchors, channels] (旧版)
                    
                    if (shapeArr.length == 3) {
                        int dim1 = (int) shapeArr[1];
                        int dim2 = (int) shapeArr[2];
                        
                        // 启发式判断: 
                        // YOLOv8 输出通常 channels 是 (4 + classes)，anchors 很大 (比如 8400)
                        // COCO (80类) -> channels = 84
                        
                        if (dim2 > dim1) {
                            // 格式: [1, 84, 8400]
                            int channels = dim1;
                            classCount = channels - 4;
                            type = TranslatorType.YOLO_V8;
                        } else {
                            // 可能是 [1, 8400, 84] ? 较少见，先按标准 YOLOv8 处理
                             int channels = dim2;
                            classCount = channels - 4;
                            type = TranslatorType.YOLO_V8;
                        }
                        
                        if (classCount <= 0) {
                           type = TranslatorType.RAW;
                           warnings.add("推断类别数量异常: " + classCount + ", 降级为 RAW 类型");
                           classCount = 0;
                        }
                    } else {
                        type = TranslatorType.RAW;
                        warnings.add("无法识别的输出形状，无法自动推断类型: " + outputShape);
                    }
                }
            } catch (Exception e) {
                warnings.add("获取输出层形状失败: " + e.getMessage());
            }

            return new InspectionResult(
                    width, 
                    height, 
                    classCount, 
                    type, 
                    String.valueOf(inputShape), 
                    String.valueOf(outputShape), 
                    warnings
            );

        } catch (Exception e) {
            log.error("模型解析失败: {}", modelPath, e);
            throw new RuntimeException("模型文件解析失败，请确认文件格式是否正确: " + e.getMessage());
        }
    }
}
