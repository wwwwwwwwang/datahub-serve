package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;

/**
 * 数据项实体类（具体数据）
 *
 * @author qrxa
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_data_item")
@Schema(description = "数据项")
public class DataItem extends BaseEntity {

    /**
     * 所属数据集ID
     */
    @Schema(description = "所属数据集ID")
    private Long dataSetId;

    /**
     * 数据项名称（如寄生虫名）
     */
    @Schema(description = "数据项名称")
    private String name;

    /**
     * 图片路径
     */
    @Schema(description = "图片路径")
    private String imagePath;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
}
