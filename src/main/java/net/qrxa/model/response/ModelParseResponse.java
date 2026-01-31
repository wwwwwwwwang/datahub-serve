package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;
import net.qrxa.model.enums.TranslatorType;

import java.util.List;

/**
 * 模型解析响应
 *
 * @author wangjian
 * @date 2026/01/31
 */
@Data
@Accessors(chain = true)
@Schema(description = "模型解析响应")
public class ModelParseResponse {

    @Schema(description = "输入宽度", example = "640")
    private Integer inputWidth;

    @Schema(description = "输入高度", example = "640")
    private Integer inputHeight;

    @Schema(description = "检测到的类别数量", example = "80")
    private Integer classCount;

    @Schema(description = "推荐的翻译器类型", example = "YOLO_V8")
    private TranslatorType recommendedTranslatorType;

    @Schema(description = "警告信息列表")
    private List<String> warningMessages;

    @Schema(description = "输入张量形状描述")
    private String inputShapeDesc;

    @Schema(description = "输出张量形状描述")
    private String outputShapeDesc;

    @Schema(description = "类别标签列表")
    private List<String> labels;
}
