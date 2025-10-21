package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 数据项导入结果响应
 * 返回导入操作的执行结果
 *
 * @author qrxa
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据项导入结果响应")
public class DataItemImportResultResponse {

    @Schema(description = "导入批次ID", example = "550e8400-e29b-41d4-a716-446655440000")
    private String importId;

    @Schema(description = "总行数", example = "100")
    private Integer totalRows;

    @Schema(description = "成功导入行数", example = "95")
    private Integer successRows;

    @Schema(description = "失败行数", example = "5")
    private Integer failedRows;

    @Schema(description = "导入耗时（毫秒）", example = "1500")
    private Long duration;

    @Schema(description = "错误信息（如果有）")
    private String errorMessage;
}

