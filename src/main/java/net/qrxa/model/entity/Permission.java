package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;
import net.qrxa.model.enums.PermissionType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 权限实体类
 * 
 * @date 2024/01/01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
@Accessors(chain = true)
@Schema(description = "权限信息")
public class Permission extends BaseEntity {

    /**
     * 父级ID
     */
    @Schema(description = "父级ID")
    private Long parentId;

    /**
     * 权限名称
     */
    @Schema(description = "权限名称")
    private String name;

    /**
     * 权限编码
     */
    @Schema(description = "权限编码")
    private String code;

    /**
     * 权限类型
     */
    @Schema(description = "权限类型")
    private PermissionType type;

    /**
     * 图标
     */
    @Schema(description = "图标")
    private String icon;

    /**
     * 路由地址
     */
    @Schema(description = "路由地址")
    private String path;

    /**
     * 组件路径
     */
    @Schema(description = "组件路径")
    private String component;

    /**
     * 排序号
     */
    @Schema(description = "排序号")
    private Integer orderNum;

    /**
     * 是否外链
     */
    @Schema(description = "是否外链")
    private Boolean isFrame;

    /**
     * 是否可见
     */
    @Schema(description = "是否可见")
    private Boolean hidden;

    /**
     * 是否缓存
     */
    @Schema(description = "是否缓存")
    private Boolean keepAlive;

    /**
     * 子权限列表
     */
    @TableField(exist = false)
    @Schema(description = "子权限列表")
    private List<Permission> children;
} 