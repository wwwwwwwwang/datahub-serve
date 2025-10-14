package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Map;

/**
 * 数据项更新请求
 * 用于更新数据项的参数封装
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据项更新请求")
public class DataItemUpdateRequest {

    @NotNull(message = "数据项ID不能为空")
    @Schema(description = "数据项ID", example = "1")
    private Long id;

    @NotNull(message = "数据集ID不能为空")
    @Schema(description = "所属数据集ID", example = "1")
    private Long dataSetId;

    @Size(max = 200, message = "数据项名称长度不能超过{max}个字符")
    @Schema(description = "数据项名称", example = "蛔虫")
    private String name;

    @Size(max = 500, message = "图片路径长度不能超过{max}个字符")
    @Schema(description = "图片路径", example = "/images/parasite/ascaris.jpg")
    private String imagePath;

    @Size(max = 1000, message = "备注长度不能超过{max}个字符")
    @Schema(description = "备注", example = "常见的肠道寄生虫")
    private String remark;

    @Schema(description = "字段值映射，key为字段ID，value为字段值")
    private Map<Long, String> fieldValues;
}
