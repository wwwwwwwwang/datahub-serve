package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;

/**
 * 数据项字段值实体类（存放录入值）
 *
 * @author qrxa
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_data_item_field_value")
@Schema(description = "数据项字段值")
public class DataItemFieldValue extends BaseEntity {

    /**
     * 数据项ID
     */
    @Schema(description = "数据项ID")
    private Long dataItemId;

    /**
     * 字段定义ID（data_field.id）
     */
    @Schema(description = "字段定义ID")
    private Long fieldId;

    /**
     * 填写的值（JSON或字符串）
     */
    @Schema(description = "填写的值")
    private String value;
}
