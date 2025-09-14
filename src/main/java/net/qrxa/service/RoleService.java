package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.Role;
import net.qrxa.model.enums.Status;

import java.util.List;

/**
 * 角色服务接口
 * 提供角色相关的业务操作
 * 
 * @date 2024/01/01
 */
public interface RoleService extends BaseService<Role> {
    /**
     * 新增角色
     * @param role 角色
     * @return 是否成功
     */
    boolean saveRole(Role role);

    /**
     * 分页查询角色列表
     *
     * @param page 分页对象
     * @param role 查询条件
     * @return 分页结果
     */
    Page<Role> pageRoles(Page<Role> page, Role role);

    /**
     * 分配权限
     *
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 是否成功
     */
    boolean assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色的权限ID列表
     *
     * @param roleId 角色ID
     * @return 权限ID列表
     */
    List<Long> getRolePermissionIds(Long roleId);

    /**
     * 修改角色状态
     *
     * @param id 角色ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateStatus(Long id, Status status);

    /**
     * 根据角色编码获取角色
     *
     * @param code 角色编码
     * @return 角色
     */
    Role getByCode(String code);

    /**
     * 检查角色是否已分配给用户
     *
     * @param roleId 角色ID
     * @return 是否已分配
     */
    boolean hasUsers(Long roleId);


    /**
     * 根据角色编码为用户分配角色
     *
     * @param userId   用户ID
     * @param roleCode 角色编码
     * @return 是否分配成功
     */
    boolean assignRoleByCode(Long userId, String roleCode);
}