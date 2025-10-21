package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 数据集DTO
 * 用于数据集信息的数据传输对象
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据集信息传输对象")
public class DataSetDTO {

    @Schema(description = "数据集ID")
    private Long id;

    @Schema(description = "数据集名称")
    private String name;

    @Schema(description = "数据集编码")
    private String code;

    @Schema(description = "描述说明")
    private String description;

    @Schema(description = "状态")
    private Status status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "关联的字段列表（已融合字段配置）")
    private List<DataField> fields;

    @Schema(description = "字段数量")
    private Long fieldCount;

    @Schema(description = "数据项数量")
    private Long itemCount;
}
