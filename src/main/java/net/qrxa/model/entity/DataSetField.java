package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;

/**
 * 数据集字段配置（关联数据集与字段）
 *
 * @author qrxa
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_data_set_field")
@Schema(description = "数据集字段配置")
public class DataSetField extends BaseEntity {

    /**
     * 数据集ID，关联 sys_data_set.id
     */
    @Schema(description = "数据集ID")
    private Long dataSetId;

    /**
     * 字段ID，关联 sys_data_field.id
     */
    @Schema(description = "字段ID")
    private Long fieldId;

    /**
     * 是否必填（可覆盖字段默认配置）
     */
    @Schema(description = "是否必填")
    private Boolean required;

    /**
     * 字段在该数据集中的排序
     */
    @Schema(description = "排序")
    private Integer sort;

    /**
     * 默认值（覆盖字段默认值）
     */
    @Schema(description = "默认值")
    private String defaultValue;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
}
