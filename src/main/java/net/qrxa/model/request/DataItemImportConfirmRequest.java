package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.vo.DataItemImportVO;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 数据项导入确认请求
 * 用于确认导入用户预览后的数据
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据项导入确认请求")
public class DataItemImportConfirmRequest {

    @NotBlank(message = "导入批次ID不能为空")
    @Schema(description = "导入批次ID（UUID）", example = "550e8400-e29b-41d4-a716-446655440000", required = true)
    private String importId;

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "数据集ID", example = "1", required = true)
    private Long dataSetId;

    @NotEmpty(message = "导入数据不能为空")
    @Schema(description = "导入的数据项列表", required = true)
    private List<DataItemImportVO> dataItems;

    @Schema(description = "是否覆盖同名数据项", example = "false")
    private Boolean overwrite = false;
}

