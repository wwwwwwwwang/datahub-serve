package net.qrxa.framework.common.inference.utils;

import ai.djl.Model;
import ai.djl.ndarray.NDList;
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
        private List<String> labels;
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

        log.info("开始解析模型: {}", modelPath);

        // 使用通用 Criteria 加载模型结构
        Criteria<NDList, NDList> criteria = Criteria.builder()
                .setTypes(NDList.class, NDList.class)
                .optModelPath(path)
                .optEngine("OnnxRuntime")
                .build();

        try (ZooModel<NDList, NDList> model = criteria.loadModel()) {
            Model underlyingModel = model.getWrappedModel();
            log.info("模型加载成功: Class={}, Name={}", underlyingModel.getClass().getName(), underlyingModel.getName());

            // 尝试强转为 OrtModel (如果类名包含 OrtModel)
            // 注意：DJL 的 OrtModel 可能没有暴露直接获取 NodeInfo 的方法，
            // 但我们可以尝试再次调用 describeInput/Output，或者解析 toString()
            // 如果底层是 SymbolBlock，describeOutput 不支持。
            
            // 针对 OrtModel 的特殊处理 (通过反射或已知结构)
            // 在 DJL 0.28+ 中，ONNX 模型通常包含输入输出的各种元数据。
            // 但日志显示 `describeOutput` 抛出 `UnsupportedOperationException`，说明可能是 SymbolBlock。
            
            // 备选方案: 直接创建一个 dummy 输入进行一次 dry run (空跑) 来获取输出形状? 
            // 不行，不知道输入大小。
            
            // 让我们尝试获取 artifact 中的 metadata
            // 或者直接打印 model 属性
            
            // 1. 分析输入层
            Shape inputShape = null;
            int width = 640;
            int height = 640;
            
            // 即使 inputShapes.get(0).getValue() 为 null，我们也尝试从 key (通常是 name) 推断
            // 或者看 properties
            
             try {
                PairList<String, Shape> inputShapes = underlyingModel.describeInput();
                if (inputShapes != null && !inputShapes.isEmpty()) {
                    log.info("Input Metadata: {}", inputShapes);
                    // OnnxRuntime 加载时，有时 shape 信息不完整 (null)，此时需要查看 Artifact 属性或 Model 属性
                    // 如果 value 为 null, 可能是动态 shape。
                    
                    Shape shape = inputShapes.get(0).getValue();
                    if (shape != null) {
                        inputShape = shape;
                    }
                }
            } catch (Exception e) {
                log.warn("无法获取输入层形状: {}", e.getMessage());
            }

            // 如果 describeInput 失败或 shape 为 null，尝试从 model property 获取 (OpenCV/DJL 有时会把 info 放在 properties)
            if (inputShape == null) {
                 String inputInfo = underlyingModel.getProperty("input_info"); 
                 log.info("Model Properties: {}", underlyingModel.getProperties());
                 if (inputInfo == null) {
                     warnings.add("无法获取输入形状 (null)且无额外属性，默认使用 640x640");
                 }
            } else if (inputShape.dimension() == 4) {
                 height = (int) inputShape.get(2);
                 width = (int) inputShape.get(3);
                 log.info("解析到输入尺寸: {}x{}", width, height);
            }

            // 2. 分析输出层
            Shape outputShape = null;
            int classCount = 0;
            TranslatorType type = TranslatorType.RAW;
            
            // 由于 describeOutput 抛异常 (not supported by SymbolBlock)
            // 我们尝试一种更底层的方法：如果它是 OrtModel，它应该包装了 OnnxRuntime 的 Session。
            // 但由于访问受限，我们只能尝试 "dry run" 或者 忽略输出解析，仅提示用户。
            
            // 尝试: 让用户知道目前只能解析到这里。
            // 或者: 创建一个默认的 dummy input (1,3,640,640) 跑一次推理?
            // 这是一个比较重的操作，但能拿到准确的 output shape。
            
            log.info("尝试通过 Dry Run (空跑) 获取输出形状...");
            List<String> labels = new ArrayList<>();
            try {
                // 构造 Dummy Input
                ai.djl.ndarray.NDManager manager = model.getNDManager();
                // 假设输入是 [1, 3, width, height] (YOLO 标准)
                // 如果上面没拿到 width/height，就用默认 640
                ai.djl.ndarray.NDArray dummyInput = manager.zeros(new Shape(1, 3, height, width));
                NDList inputList = new NDList(dummyInput);
                
                // 执行预测
                try (ai.djl.inference.Predictor<NDList, NDList> predictor = model.newPredictor()) {
                     NDList outputList = null;
                     
                     try {
                        outputList = predictor.predict(inputList);
                     } catch (Exception e) {
                         // 捕获输入尺寸不匹配异常，例如: "Got: 640 Expected: 224"
                         String msg = e.getMessage();
                         if (msg != null && msg.contains("Expected:")) {
                             log.warn("Dry Run 尺寸不匹配，尝试自动调整尝试: {}", msg);
                             // 提取期望尺寸 (简单的正则表达式或字符串解析)
                             // 假设格式中有 "Expected: 224"
                             try {
                                 String[] parts = msg.split("Expected:");
                                 if (parts.length > 1) {
                                     String numStr = parts[1].trim().split("[^0-9]")[0];
                                     int expectedSize = Integer.parseInt(numStr);
                                     
                                     log.info("检测到期望输入尺寸: {}", expectedSize);
                                     if (expectedSize > 0 && expectedSize < 4096) {
                                         // 更新 width/height 以便返回正确结果
                                         width = expectedSize;
                                         height = expectedSize; // 假设方形输入
                                         
                                         // 重试 Dry Run
                                         ai.djl.ndarray.NDArray retryInput = manager.zeros(new Shape(1, 3, height, width));
                                         outputList = predictor.predict(new NDList(retryInput));
                                     }
                                 }
                             } catch (Exception parseEx) {
                                 log.warn("解析期望尺寸失败", parseEx);
                             }
                         }
                         
                         if (outputList == null) {
                             throw e; // 如果没恢复成功，抛出原始异常
                         }
                     }
                
                     if (outputList != null && !outputList.isEmpty()) {
                     ai.djl.ndarray.NDArray output = outputList.get(0);
                     outputShape = output.getShape();
                     log.info("Dry Run 成功，输出形状: {}", outputShape);
                     
                     // 1. 优先尝试提取标签
                     try {
                         String namesJson = underlyingModel.getProperty("names");
                         if (namesJson == null) namesJson = underlyingModel.getProperty("labels");
                         if (namesJson == null) namesJson = underlyingModel.getProperty("class_names");
 
                         if (namesJson != null) {
                             log.info("发现标签元数据: {}", namesJson);
                             String content = namesJson.trim();
                             if (content.startsWith("{") && content.endsWith("}")) {
                                 content = content.substring(1, content.length() - 1);
                                 String[] pairs = content.split(",");
                                 for (String pair : pairs) {
                                     String[] kv = pair.split(":");
                                     if (kv.length == 2) {
                                         labels.add(kv[1].trim().replace("'", "").replace("\"", ""));
                                     }
                                 }
                             } else if (content.startsWith("[") && content.endsWith("]")) {
                                 content = content.substring(1, content.length() - 1);
                                 String[] items = content.split(",");
                                 for (String item : items) {
                                     labels.add(item.trim().replace("'", "").replace("\"", ""));
                                 }
                             }
                         }
                     } catch (Exception e) {
                         log.warn("辅助标签解析失败", e);
                     }

                     // 2. 分析输出
                     long[] shapeArr = outputShape.getShape();
                      if (shapeArr.length == 3) {
                        int dim1 = (int) shapeArr[1];
                        int dim2 = (int) shapeArr[2];
                         int channels;
                         if (dim2 > dim1) {
                             channels = dim1;
                         } else {
                             channels = dim2;
                         }

                         // 核心判别逻辑
                         if (!labels.isEmpty()) {
                             int numLabels = labels.size();
                             if (channels == numLabels + 5) {
                                 type = TranslatorType.YOLO_V5;
                                 classCount = numLabels;
                                 log.info("根据标签数匹配: 判定为 YOLO_V5 (Channels={} = Labels{}+5)", channels, numLabels);
                             } else if (channels == numLabels + 4) {
                                 // V8 和 V11 都是 classes + 4
                                 // 尝试进一步通过描述区分 (如果存在)
                                 String description = underlyingModel.getProperty("description");
                                 if (description != null && (description.contains("11.") || description.contains("YOLO11"))) {
                                     type = TranslatorType.YOLO_V11;
                                     log.info("根据元数据判定为 YOLO_V11");
                                 } else {
                                     type = TranslatorType.YOLO_V8;
                                     log.info("根据标签数匹配: 判定为 YOLO_V8 (Channels={} = Labels{}+4)", channels, numLabels);
                                 }
                                 classCount = numLabels;
                             } else {
                                 // 不完全匹配，默认回退到 V8 并给出警告
                                 type = TranslatorType.YOLO_V8;
                                 classCount = channels - 4;
                                 warnings.add("通道数(" + channels + ")与标签数(" + numLabels + ")不符合常规 YOLO 公式，默认为 V8");
                             }
                         } else {
                             // 无标签情况，默认假设 V8
                             type = TranslatorType.YOLO_V8;
                             classCount = channels - 4;
                             warnings.add("未找到标签元数据，无法精确区分 V5/V8/V11，默认按 V8 处理 (ClassCount=" + classCount + ")");
                         }
                        if (classCount <= 0) {
                           type = TranslatorType.RAW;
                           warnings.add("推断类别数量异常: " + classCount);
                        }
                    } else if (shapeArr.length == 2) {
                        // 2D 输出通常是分类模型: [batch, classes]
                        // 例如: (1, 12) -> 12 类
                        classCount = (int) shapeArr[1];
                        type = TranslatorType.CLASSIFICATION;
                        log.info("识别为分类模型 (2D), 类别数: {}", classCount);
                    } else if (shapeArr.length == 4 && shapeArr[2] == 1 && shapeArr[3] == 1) {
                        // 4D 输出但空间维度为 1x1: [batch, classes, 1, 1]
                        classCount = (int) shapeArr[1];
                        type = TranslatorType.CLASSIFICATION;
                        log.info("识别为分类模型 (4D Squeeze), 类别数: {}", classCount);
                    } else {
                        warnings.add("Dry Run 输出形状不符合 YOLO/Classification 特征: " + outputShape);
                    }
                }
                } // End try predictor
            } catch (Exception e) {
                log.error("Dry Run 失败", e);
                warnings.add("尝试空跑推断失败，无法获取输出形状: " + e.getMessage());
            }

            // 3. 标签已在上方解析

            return new InspectionResult(
                    width, 
                    height, 
                    classCount, 
                    type, 
                    String.valueOf(inputShape), 
                    String.valueOf(outputShape),
                    labels,
                    warnings
            );

        } catch (Exception e) {
            log.error("模型解析失败: {}", modelPath, e);
            throw new RuntimeException("模型文件解析失败: " + e.getMessage());
        }
    }
}
