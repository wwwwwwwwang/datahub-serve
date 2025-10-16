package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;
import net.qrxa.model.enums.ComponentType;

/**
 * 数据字段实体类
 *
 * @author qrxa
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_data_field")
@Schema(description = "数据字段")
public class DataField extends BaseEntity {

    /**
     * 字段名称
     */
    @Schema(description = "字段名称")
    private String name;

    /**
     * 字段编码
     */
    @Schema(description = "字段编码")
    private String code;

    /**
     * 前端组件类型
     */
    @Schema(description = "前端组件类型")
    private ComponentType component;

    /**
     * 是否必填
     */
    @Schema(description = "是否必填")
    private Boolean required;

    /**
     * 排序
     */
    @Schema(description = "排序")
    private Integer sort;

    /**
     * 默认值
     */
    @Schema(description = "默认值")
    private String defaultValue;

    /**
     * 占位提示
     */
    @Schema(description = "占位提示")
    private String placeholder;

    /**
     * 可选项（JSON格式）
     */
    @Schema(description = "可选项")
    private String options;

    /**
     * 字段说明
     */
    @Schema(description = "字段说明")
    private String description;
}
