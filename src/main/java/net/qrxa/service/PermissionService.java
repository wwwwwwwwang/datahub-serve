package net.qrxa.service;

import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.Permission;
import net.qrxa.model.vo.RouterVo;

import java.util.List;

/**
 * 权限服务接口
 * 提供权限管理相关的业务操作
 * 
 * @date 2024/01/01
 */
public interface PermissionService extends BaseService<Permission> {

    /**
     * 获取用户的路由菜单
     *
     * @return 路由列表
     */
    List<RouterVo> getUserRouters();

    /**
     * 获取权限树
     * 将权限列表转换为树形结构
     *
     * @return 权限树
     */
    List<Permission> getPermissionTree();

    /**
     * 根据用户ID获取权限列表
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    List<Permission> getPermissionsByUserId(Long userId);

    /**
     * 根据角色ID获取权限列表
     *
     * @param roleId 角色ID
     * @return 权限列表
     */
    List<Permission> getPermissionsByRoleId(Long roleId);

    /**
     * 检查权限编码是否存在
     *
     * @param code 权限编码
     * @param excludeId 排除的权限ID
     * @return 是否存在
     */
    boolean checkCodeExists(String code, Long excludeId);
} 