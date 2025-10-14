package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 数据集字段移除请求
 * 用于从数据集移除字段的关联关系
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据集字段移除请求")
public class DataSetFieldRemoveRequest {

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "数据集ID", example = "1", required = true)
    private Long dataSetId;

    @NotEmpty(message = "字段ID列表不能为空")
    @Schema(description = "字段ID列表", example = "[1, 2, 3]", required = true)
    private List<Long> fieldIds;
}

