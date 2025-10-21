package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 数据项导入预览请求
 * 用于上传Excel文件并预览数据
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据项导入预览请求")
public class DataItemImportPreviewRequest {

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "数据集ID", example = "1", required = true)
    private Long dataSetId;

    @Schema(description = "是否覆盖同名数据项", example = "false")
    private Boolean overwrite = false;
}

