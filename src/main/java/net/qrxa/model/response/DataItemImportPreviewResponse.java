package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.qrxa.model.vo.DataItemImportVO;

import java.util.List;

/**
 * 数据项导入预览响应
 * 返回Excel解析后的数据和验证结果
 *
 * @author qrxa
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据项导入预览响应")
public class DataItemImportPreviewResponse {

    @Schema(description = "导入批次ID（UUID）", example = "550e8400-e29b-41d4-a716-446655440000")
    private String importId;

    @Schema(description = "数据集ID", example = "1")
    private Long dataSetId;

    @Schema(description = "总行数", example = "100")
    private Integer totalRows;

    @Schema(description = "有效行数", example = "95")
    private Integer validRows;

    @Schema(description = "错误行数", example = "5")
    private Integer errorRows;

    @Schema(description = "预览数据列表（包含所有数据，含验证结果）")
    private List<DataItemImportVO> previewData;

    @Schema(description = "仅包含错误的数据列表（方便前端单独展示错误）")
    private List<DataItemImportVO> errorData;

    @Schema(description = "字段列表（用于前端展示表头）")
    private List<FieldHeader> fieldHeaders;

    /**
     * 字段表头信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "字段表头信息")
    public static class FieldHeader {
        @Schema(description = "字段ID")
        private Long fieldId;

        @Schema(description = "字段名称")
        private String fieldName;

        @Schema(description = "字段编码")
        private String fieldCode;

        @Schema(description = "是否必填")
        private Boolean required;
    }
}

