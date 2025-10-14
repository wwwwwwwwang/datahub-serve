package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.Status;

/**
 * 数据集查询请求
 * 用于查询数据集的参数封装
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据集查询请求")
public class DataSetQueryRequest {

    @Schema(description = "数据集名称（模糊匹配）", example = "寄生虫")
    private String name;

    @Schema(description = "数据集编码（模糊匹配）", example = "parasite")
    private String code;

    @Schema(description = "状态", example = "ENABLED")
    private Status status;
}
