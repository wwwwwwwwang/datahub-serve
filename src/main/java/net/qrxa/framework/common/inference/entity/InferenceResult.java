package net.qrxa.framework.common.inference.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.qrxa.model.enums.TranslatorType;

import java.io.Serializable;

/**
 * 推理结果封装类
 * 
 * @param <T> 结果类型
 * @author wangjian
 * @date 2026/01/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "推理结果")
public class InferenceResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    @Schema(description = "是否成功")
    private boolean success;

    /**
     * 结果类型
     */
    @Schema(description = "结果类型")
    private TranslatorType resultType;

    /**
     * 推理结果
     */
    @Schema(description = "推理结果")
    private T result;

    /**
     * 结果图片路径 (检测模型会绘制框)
     */
    @Schema(description = "结果图片路径")
    private String resultImagePath;

    /**
     * 推理耗时 (毫秒)
     */
    @Schema(description = "推理耗时(ms)")
    private long inferenceTimeMs;

    /**
     * 错误信息
     */
    @Schema(description = "错误信息")
    private String errorMessage;

    /**
     * 创建成功结果
     */
    public static <T> InferenceResult<T> success(T result, TranslatorType type, long timeMs) {
        return InferenceResult.<T>builder()
                .success(true)
                .result(result)
                .resultType(type)
                .inferenceTimeMs(timeMs)
                .build();
    }

    /**
     * 创建成功结果 (带图片路径)
     */
    public static <T> InferenceResult<T> success(T result, TranslatorType type, String imagePath, long timeMs) {
        return InferenceResult.<T>builder()
                .success(true)
                .result(result)
                .resultType(type)
                .resultImagePath(imagePath)
                .inferenceTimeMs(timeMs)
                .build();
    }

    /**
     * 创建失败结果
     */
    public static <T> InferenceResult<T> failure(String errorMessage) {
        return InferenceResult.<T>builder()
                .success(false)
                .errorMessage(errorMessage)
                .build();
    }

    /**
     * 创建失败结果 (带异常)
     */
    public static <T> InferenceResult<T> failure(Throwable e) {
        return InferenceResult.<T>builder()
                .success(false)
                .errorMessage(e.getMessage())
                .build();
    }
}
