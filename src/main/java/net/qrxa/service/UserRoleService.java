package net.qrxa.service;

import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.UserRole;

import java.util.List;

public interface UserRoleService extends BaseService<UserRole> {
    /**
     * 获取当前用户已分配的角色
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Long> getUserRolesByUserId(Long userId);

    /**
     * 当前用户是否拥有指定角色
     */
    boolean hasRole(Long userId, Long roleId);

    /**
     * 根据角色编码为用户分配角色
     *
     * @param userId   用户ID
     * @param roleCode 角色编码
     * @return 是否分配成功
     */
    boolean assignRoleByCode(Long userId, String roleCode);
}