package net.qrxa.framework.common.onnx.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.qrxa.framework.common.utils.ServiceAssert;

import java.io.Serializable;
import java.util.List;

/**
 * 模型预测结果统一封装类
 * 
 * <p>该类用于统一封装不同类型的AI模型预测结果，包括图像分类和目标检测。
 * 通过泛型设计，确保类型安全的同时避免字段重复。</p>
 * 
 * <p>使用示例：</p>
 * <pre>{@code
 * // 分类结果
 * ModelResult<List<ClassScore>> classificationResult = ModelResult.forClassification(
 *     "/path/to/image.jpg", 
 *     Arrays.asList(ClassScore.builder().className("cat").score(0.95f).index(0).build())
 * );
 * 
 * // 检测结果
 * ModelResult<List<float[]>> detectionResult = ModelResult.forDetection(
 *     "/path/to/image.jpg",
 *     Arrays.asList(new float[]{100, 100, 200, 200, 0.9f, 1})
 * );
 * }</pre>
 * 
 * @param <T> 结果数据类型，通常为 List<ClassScore>（分类）或 List<float[]>（检测）
 * @author wangjian
 * @date 2025/1/15
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模型预测结果")
public class ModelResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 结果类型
     * 
     * <p>用于区分不同的AI任务类型：</p>
     * <ul>
     *   <li>CLASSIFICATION: 图像分类任务</li>
     *   <li>DETECTION: 目标检测任务</li>
     * </ul>
     */
    @Schema(description = "结果类型", example = "CLASSIFICATION", allowableValues = {"CLASSIFICATION", "DETECTION"})
    private ResultType resultType;

    /**
     * 结果图片路径
     * 
     * <p>存储处理后的图片路径，通常包含检测框或分类标注的可视化结果。</p>
     */
    @Schema(description = "结果图片路径", example = "/uploads/images/result_20250115_123456.jpg")
    private String imgPath;

    /**
     * 结果数据
     * 
     * <p>根据resultType的不同，存储不同类型的结果数据：</p>
     * <ul>
     *   <li>CLASSIFICATION: List<ClassScore> - 分类结果列表，包含类别名称、置信度等</li>
     *   <li>DETECTION: List<float[]> - 检测结果列表，每个float[]包含[x1, y1, x2, y2, confidence, classId]</li>
     * </ul>
     */
    @Schema(description = "结果数据")
    private T results;

    /**
     * 结果类型枚举
     * 
     * <p>定义了支持的AI任务类型，便于类型判断和扩展。</p>
     */
    public enum ResultType {
        /**
         * 图像分类任务
         * 用于识别图像中的主要对象类别
         */
        CLASSIFICATION,
        
        /**
         * 目标检测任务
         * 用于检测图像中多个对象的位置和类别
         */
        DETECTION
    }

    /**
     * 分类结果内部类
     * 
     * <p>用于封装图像分类任务的结果，包含类别名称、置信度分数和类别索引。</p>
     * 
     * @author wangjian
     * @date 2025/1/15
     * @version 1.0
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "分类结果项")
    public static class ClassScore implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 类别名称
         * 
         * <p>人类可读的类别名称，如"cat"、"dog"等。</p>
         */
        @Schema(description = "类别名称", example = "cat")
        private String className;

        /**
         * 置信度分数
         * 
         * <p>模型对该类别的预测置信度，取值范围[0.0, 1.0]，数值越高表示模型越确信。</p>
         */
        @Schema(description = "置信度分数", example = "0.95", minimum = "0.0", maximum = "1.0")
        private Float score;

        /**
         * 类别索引
         * 
         * <p>类别在模型输出中的索引位置，用于程序内部处理。</p>
         */
        @Schema(description = "类别索引", example = "0")
        private Integer index;

        /**
         * 重写toString方法，提供友好的字符串表示
         * 
         * @return 格式化的字符串，如"cat: 0.9500"
         */
        @Override
        public String toString() {
            return String.format("%s: %.4f", className, score);
        }
    }

    /**
     * 创建分类结果的静态工厂方法
     * 
     * <p>提供便捷的方式创建图像分类结果，自动设置resultType为CLASSIFICATION。</p>
     * 
     * @param imgPath 结果图片路径
     * @param results 分类结果列表
     * @return 分类结果对象
     * @throws IllegalArgumentException 如果参数为null
     */
    public static ModelResult<List<ClassScore>> forClassification(String imgPath, List<ClassScore> results) {
        ServiceAssert.notNull(imgPath, "图片路径不能为null");
        ServiceAssert.notNull(results, "分类结果不能为null");
        
        return ModelResult.<List<ClassScore>>builder()
                .resultType(ResultType.CLASSIFICATION)
                .imgPath(imgPath)
                .results(results)
                .build();
    }

    /**
     * 创建检测结果的静态工厂方法
     * 
     * <p>提供便捷的方式创建目标检测结果，自动设置resultType为DETECTION。</p>
     * 
     * @param imgPath 结果图片路径
     * @param results 检测结果列表，每个float[]包含[x1, y1, x2, y2, confidence, classId]
     * @return 检测结果对象
     * @throws IllegalArgumentException 如果参数为null
     */
    public static ModelResult<List<float[]>> forDetection(String imgPath, List<float[]> results) {
        ServiceAssert.notNull(imgPath, "图片路径不能为null");
        ServiceAssert.notNull(results, "检测结果不能为null");
        
        return ModelResult.<List<float[]>>builder()
                .resultType(ResultType.DETECTION)
                .imgPath(imgPath)
                .results(results)
                .build();
    }

    /**
     * 检查是否为分类结果
     * 
     * @return 如果是分类结果返回true，否则返回false
     */
    public boolean isClassification() {
        return ResultType.CLASSIFICATION.equals(this.resultType);
    }

    /**
     * 检查是否为检测结果
     * 
     * @return 如果是检测结果返回true，否则返回false
     */
    public boolean isDetection() {
        return ResultType.DETECTION.equals(this.resultType);
    }

    /**
     * 获取分类结果（类型安全）
     * 
     * <p>当resultType为CLASSIFICATION时，安全地返回分类结果列表。</p>
     * 
     * @return 分类结果列表，如果不是分类结果则返回null
     */
    @SuppressWarnings("unchecked")
    public List<ClassScore> getClassificationResults() {
        if (isClassification()) {
            return (List<ClassScore>) this.results;
        }
        return null;
    }

    /**
     * 获取检测结果（类型安全）
     * 
     * <p>当resultType为DETECTION时，安全地返回检测结果列表。</p>
     * 
     * @return 检测结果列表，如果不是检测结果则返回null
     */
    @SuppressWarnings("unchecked")
    public List<float[]> getDetectionResults() {
        if (isDetection()) {
            return (List<float[]>) this.results;
        }
        return null;
    }
}
