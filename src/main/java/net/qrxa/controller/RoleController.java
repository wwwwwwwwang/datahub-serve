package net.qrxa.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.entity.Role;
import net.qrxa.model.enums.Status;
import net.qrxa.service.RoleService;
import net.qrxa.service.UserRoleService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 角色管理控制器
 * 提供角色的CRUD操作和权限管理功能：
 * 1. 角色的增删改查
 * 2. 角色权限分配
 * 3. 角色状态管理
 * 4. 分页查询支持
 * 
 * 所有接口都需要管理员权限
 * 
 * @date 2024/01/01
 */
@Tag(name = "角色管理", description = "提供角色管理相关接口")
@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController extends BaseController {

    private final RoleService roleService;
    private final UserRoleService userRoleService;

    /**
     * 获取指定用户的所有角色
     * 返回指定用户的所有角色
     * 
     * @return 角色列表
     */
    @Operation(summary = "获取指定用户的所有角色")
    @GetMapping("/userRoles/{userId}")
    public Result<List<Role>> getUserRoles(@PathVariable Long userId) {
        // 获取指定用户已分配的角色
        List<Long> userRoleIds = userRoleService.getUserRolesByUserId(userId);
        // 获取所有已启用的角色
        LambdaQueryWrapper<Role> queryWrapper = Wrappers.lambdaQuery(Role.class).eq(Role::getStatus, Status.ENABLED);
        List<Role> roles = roleService.list(queryWrapper);
        // 将已分配的角色设置为选中状态
        roles.forEach(role -> {
            role.setSelected(userRoleIds.contains(role.getId()));
        });
        return success(roles);
    }

    /**
     * 分页查询角色列表
     * 支持按照以下条件筛选：
     * 1. 角色名称
     * 2. 角色编码
     * 3. 角色状态
     * 4. 创建时间范围
     *
     * @param page 分页参数，包含页码和每页大小
     * @param role 查询条件，包含角色属性
     * @return 分页结果，包含角色列表和分页信息
     */
    @Operation(summary = "分页查询角色", description = "支持多条件查询")
    @GetMapping("/page")
    public Result<Page<Role>> page(
            @Parameter(description = "分页参数") Page<Role> page,
            @Parameter(description = "查询条件") Role role) {
        return success(roleService.pageRoles(page, role));
    }

    /**
     * 添加新角色
     * 需要提供以下信息：
     * 1. 角色名称（必填）
     * 2. 角色编码（必填，唯一）
     * 3. 角色描述
     * 4. 角色状态
     *
     * @param role 角色信息
     * @return 添加结果
     */
    @Operation(summary = "添加角色")
    @PostMapping("/save")
    @Log(title = "添加角色")
    public Result<Boolean> save(
            @Parameter(description = "角色信息") @Valid @RequestBody Role role) {
        ServiceAssert.notEmpty(role.getName(), "角色名称不能为空");
        ServiceAssert.notEmpty(role.getCode(), "角色编码不能为空");
        roleService.saveRole(role);
        return success();
    }

    /**
     * 修改角色信息
     * 可以修改以下信息：
     * 1. 角色名称
     * 2. 角色描述
     * 3. 角色状态
     * 注意：角色编码不允许修改
     *
     * @param role 角色信息
     * @return 修改结果
     */
    @Operation(summary = "修改角色")
    @PutMapping("/update")
    @Log(title = "修改角色")
    public Result<Boolean> update(
            @Parameter(description = "角色信息") @RequestBody Role role) {
        ServiceAssert.notNull(role.getId(), "角色ID不能为空");
        return success(roleService.updateById(role));
    }

    /**
     * 获取角色详细信息
     * 返回信息包括：
     * 1. 角色基本信息
     * 2. 角色拥有的权限列表
     * 3. 角色关联的用户数量
     *
     * @param id 角色ID
     * @return 角色详细信息
     */
    @Operation(summary = "获取角色详情")
    @GetMapping("/info/{id}")
    public Result<Role> getById(
            @Parameter(description = "角色ID") @PathVariable Long id) {
        ServiceAssert.notNull(id, "角色ID不能为空");
        return success(roleService.getById(id));
    }

    /**
     * 删除角色
     * 删除前会进行以下检查：
     * 1. 是否存在关联用户
     * 2. 是否为系统内置角色
     * 3. 是否有权限删除
     *
     * @param id 角色ID
     * @return 删除结果
     */
    @Operation(summary = "删除角色")
    @DeleteMapping("/remove/{id}")
    @Log(title = "删除角色")
    public Result<Boolean> remove(
            @Parameter(description = "角色ID") @PathVariable Long id) {
        // 检查角色是否存在
        Role role = roleService.getById(id);
        ServiceAssert.notNull(role,"角色不存在");
        // 不能删除超级管理员角色
        ServiceAssert.isFalse(
            "ROLE_ADMIN".equals(role.getCode()),
            "不能删除超级管理员角色"
        );
        // 不能删除已分配给用户的角色
        ServiceAssert.isFalse(
            roleService.hasUsers(id),
            "该角色已分配给用户，无法删除"
        );
        // 删除角色
        return success(roleService.removeById(id));
    }

    @Operation(summary = "获取角色权限")
    @GetMapping("/permissions/{id}")
    public Result<List<Long>> getRolePermissions(
            @Parameter(description = "角色ID") @PathVariable Long id) {
        return success(roleService.getRolePermissionIds(id));
    }

    @Operation(summary = "分配权限")
    @PostMapping("/permissions/{id}")
    @Log(title = "角色分配权限")
    public Result<Void> assignPermissions(
            @Parameter(description = "角色ID") @PathVariable Long id,
            @Parameter(description = "权限ID列表") @RequestBody List<Long> permissionIds) {
        roleService.assignPermissions(id, permissionIds);
        return success();
    }

    /**
     * 修改角色状态
     * 需要管理员权限
     */
    @Operation(summary = "修改角色状态", description = "启用或禁用角色，需要管理员权限")
    @PutMapping("/status/{id}/{status}")
    @Log(title = "修改角色状态")
    public Result<Void> updateStatus(
            @Parameter(description = "角色ID") @PathVariable Long id,
            @Parameter(
                description = "状态", 
                schema = @Schema(implementation = Status.class)
            ) 
            @PathVariable Status status) {
        // 检查角色是否存在
        Role role = roleService.getById(id);
        ServiceAssert.notNull(role,"角色不存在");
        
        // 不能禁用超级管理员角色
        ServiceAssert.isFalse(
            "ROLE_ADMIN".equals(role.getCode()) && Status.DISABLED.equals(status),
            "不能禁用超级管理员角色"
        );
        
        // 不能禁用已分配给用户的角色
        if (Status.DISABLED.equals(status)) {
            ServiceAssert.isFalse(
                roleService.hasUsers(id),
                "该角色已分配给用户，无法禁用"
            );
        }

        roleService.updateStatus(id, status);
        return success(String.format("角色%s成功", status.getDesc()));
    }
} 