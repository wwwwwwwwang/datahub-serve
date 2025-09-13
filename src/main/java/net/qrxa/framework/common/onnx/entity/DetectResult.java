package net.qrxa.framework.common.onnx.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "检测结果")
@Builder
public class DetectResult {

    /**
     * 检测结果图片路径
     */
    @Schema(description = "检测结果图片路径")
    private String imgPath;
    /**
     * 检测结果
     */
    @Schema(description = "检测结果")
    private List<float[]> detections;
}
