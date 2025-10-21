package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 数据项查询请求
 * 用于查询数据项的参数封装
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据项查询请求")
public class DataItemQueryRequest {

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "数据集ID", example = "1", required = true)
    private Long dataSetId;

    @Schema(description = "搜索关键词（仅搜索动态字段值）", example = "5mm")
    private String keyword;

    @Schema(description = "数据项名称（模糊匹配）", example = "蛔虫")
    private String name;

    @Schema(description = "备注（模糊匹配）", example = "常见寄生虫")
    private String remark;

    @Schema(description = "是否有图片", example = "true")
    private Boolean hasImage;
}
