package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 数据集字段配置更新请求
 * 用于更新数据集中字段的配置信息
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据集字段配置更新请求")
public class DataSetFieldUpdateRequest {

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "数据集ID", example = "1", required = true)
    private Long dataSetId;

    @NotNull(message = "字段ID不能为空")
    @Schema(description = "字段ID", example = "1", required = true)
    private Long fieldId;

    @Schema(description = "是否必填", example = "true")
    private Boolean required;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Size(max = 500, message = "默认值长度不能超过{max}个字符")
    @Schema(description = "默认值", example = "default value")
    private String defaultValue;

    @Schema(description = "备注", example = "备注信息")
    private String remark;
}

