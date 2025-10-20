package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.dto.DataItemFieldValueDto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据项详情响应
 * 用于数据项详情接口返回，包含完整的字段信息
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据项详情响应")
public class DataItemDetailResponse {

    @Schema(description = "数据项ID", example = "1")
    private Long id;

    @Schema(description = "所属数据集ID", example = "1")
    private Long dataSetId;

    @Schema(description = "数据项名称", example = "蛔虫")
    private String name;

    @Schema(description = "图片路径", example = "/images/parasite/ascaris.jpg")
    private String imagePath;

    @Schema(description = "备注", example = "常见的肠道寄生虫")
    private String remark;

    @Schema(description = "字段值列表，包含字段ID、名称和值")
    private List<DataItemFieldValueDto> fieldValues;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

