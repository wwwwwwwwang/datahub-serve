package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.Status;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 数据集更新请求
 * 用于更新数据集的参数封装
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据集更新请求")
public class DataSetUpdateRequest {

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "数据集ID", example = "1")
    private Long id;

    @Size(min = 1, max = 100, message = "数据集名称长度必须在{min}-{max}个字符之间")
    @Schema(description = "数据集名称", example = "寄生虫数据集")
    private String name;

    @Size(min = 1, max = 100, message = "数据集编码长度必须在{min}-{max}个字符之间")
    @Schema(description = "数据集编码（英文唯一标识）", example = "parasite")
    private String code;

    @Size(max = 500, message = "描述长度不能超过{max}个字符")
    @Schema(description = "描述说明", example = "寄生虫相关数据的集合")
    private String description;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态", example = "ENABLED")
    private Status status;
}
