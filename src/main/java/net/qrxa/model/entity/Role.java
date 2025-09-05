package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;
import net.qrxa.model.enums.Status;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 角色实体类
 * 
 * @date 2024/01/01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_role")
@Schema(description = "角色信息")
public class Role extends BaseEntity {

    /**
     * 是否被选中
     */
    @Schema(description = "是否被选中")
    @TableField(exist = false)
    private Boolean selected;

    /**
     * 角色名称
     */
    @Schema(description = "角色名称")
    private String name;

    /**
     * 角色编码
     */
    @Schema(description = "角色编码")
    private String code;

    /**
     * 角色描述
     */
    @Schema(description = "角色描述")
    private String description;

    /**
     * 排序号
     */
    @Schema(description = "排序号")
    private Integer orderNum;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Status status;
} 