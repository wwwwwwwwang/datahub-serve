package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;
import net.qrxa.model.enums.Status;

/**
 * 数据集实体类
 *
 * @author qrxa
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_data_set")
@Schema(description = "数据集")
public class DataSet extends BaseEntity {

    /**
     * 数据集名称，如"寄生虫"
     */
    @Schema(description = "数据集名称")
    private String name;

    /**
     * 数据集编码（英文唯一标识）
     */
    @Schema(description = "数据集编码")
    private String code;

    /**
     * 描述说明
     */
    @Schema(description = "描述说明")
    private String description;

    /**
     * 状态：1-启用，0-禁用
     */
    @Schema(description = "状态", example = "ENABLED")
    private Status status;
}
