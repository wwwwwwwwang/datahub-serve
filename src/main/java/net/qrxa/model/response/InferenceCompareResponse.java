package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 推理比对结果响应
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Data
@Schema(description = "推理比对结果")
public class InferenceCompareResponse {

    @Schema(description = "ONNX 推理结果 (旧版)")
    private Object onnxResult;

    @Schema(description = "DJL 推理结果 (新版)")
    private Object djlResult;

    @Schema(description = "ONNX 推理耗时 (毫秒)")
    private Long onnxTimeMs;

    @Schema(description = "DJL 推理耗时 (毫秒)")
    private Long djlTimeMs;

    @Schema(description = "ONNX 是否成功")
    private Boolean onnxSuccess;

    @Schema(description = "DJL 是否成功")
    private Boolean djlSuccess;

    @Schema(description = "ONNX 错误信息")
    private String onnxError;

    @Schema(description = "DJL 错误信息")
    private String djlError;

    @Schema(description = "性能对比 (正数表示 DJL 更快)")
    private Long performanceDiffMs;

    @Schema(description = "性能提升百分比")
    private String performanceImprovement;
}
