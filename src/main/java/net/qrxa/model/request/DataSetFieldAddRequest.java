package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 数据集字段添加请求
 * 用于添加字段到数据集的关联关系
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据集字段添加请求")
public class DataSetFieldAddRequest {

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "数据集ID", example = "1", required = true)
    private Long dataSetId;

    @NotEmpty(message = "字段ID列表不能为空")
    @Schema(description = "字段ID列表", example = "[1, 2, 3]", required = true)
    private List<Long> fieldIds;
}

