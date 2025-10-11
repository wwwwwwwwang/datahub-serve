package net.qrxa.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.cache.service.ResourceCacheService;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.RoleMapper;
import net.qrxa.model.entity.Role;
import net.qrxa.model.entity.RolePermission;
import net.qrxa.model.entity.UserRole;
import net.qrxa.model.enums.Status;
import net.qrxa.service.RolePermissionService;
import net.qrxa.service.RoleService;
import net.qrxa.service.UserRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 * 提供角色管理相关的业务逻辑实现
 * 
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends BaseServiceImpl<RoleMapper, Role> implements RoleService {

    private final RolePermissionService rolePermissionService;
    private final UserRoleService userRoleService;
    private final ResourceCacheService resourceCacheService;

    /**
     * 新增角色
     *
     * @param role 角色
     */
    @Override
    public void saveRole(Role role) {
        // 检查角色编码是否唯一
        ServiceAssert.isNull(
            lambdaQuery().eq(Role::getCode, role.getCode()).one(),
            "角色编码已存在"
        );
        // 设置默认值
        role.setStatus(Status.DISABLED);
        // 保存角色
        ServiceAssert.state(save(role), "保存角色失败");
    }

    /**
     * 分页查询角色列表
     * 支持按角色名称和编码模糊搜索
     *
     * @param page 分页对象
     * @param role 查询条件
     * @return 分页结果
     */
    @Override
    public Page<Role> pageRoles(Page<Role> page, Role role) {
        LambdaQueryWrapper<Role> wrapper = Wrappers.lambdaQuery();
        if (Objects.nonNull(role)) {
            wrapper.like(StrUtil.isNotBlank(role.getName()), Role::getName, role.getName())
                    .like(StrUtil.isNotBlank(role.getCode()), Role::getCode, role.getCode())
                    .like(StrUtil.isNotBlank(role.getDescription()), Role::getDescription, role.getDescription())
                    .eq(Objects.nonNull(role.getStatus()), Role::getStatus, role.getStatus())
                    .orderByAsc(Role::getId);
        }
        return page(page, wrapper);
    }

    /**
     * 更新角色
     * 检查角色编码是否存在（排除自身）
     *
     * @param role 角色对象
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean updateById(Role role) {
        ServiceAssert.notNull(role, "角色信息不能为空");
        ServiceAssert.notNull(role.getId(), "角色ID不能为空");
        ServiceAssert.notEmpty(role.getCode(), "角色编码不能为空");
        ServiceAssert.notEmpty(role.getName(), "角色名称不能为空");
        
        Role existRole = getById(role.getId());
        ServiceAssert.notNull(existRole, "角色不存在");
        
        // 不能修改超级管理员角色的编码
        ServiceAssert.isFalse(
            SystemConstants.ROLE_ADMIN.equals(existRole.getCode()),
            "不能修改超级管理员角色的编码"
        );
        
        // 检查角色编码是否存在（排除自身）
        if (!Objects.equals(existRole.getCode(), role.getCode())) {
            ServiceAssert.isNull(
                lambdaQuery()
                    .eq(Role::getCode, role.getCode())
                    .ne(Role::getId, role.getId())
                    .one(),
                "角色编码已存在"
            );
        }
        boolean result = super.updateById(role);
        if (result){
            // 更新缓存
            resourceCacheService.doCacheAll();
        }
        return result;
    }

    /**
     * 删除角色
     * 同时删除角色权限关联关系
     *
     * @param id 角色ID
     * @return 是否成功
     */
    @Override
    @Transactional
    public boolean removeById(Serializable id) {
        ServiceAssert.notNull(id, "角色ID不能为空");
        
        Role role = getById(id);
        ServiceAssert.notNull(role, "角色不存在");
        
        // 不能删除超级管理员角色
        ServiceAssert.isFalse(
                SystemConstants.ROLE_ADMIN.equals(role.getCode()),
            "不能删除超级管理员角色"
        );

        // 检查是否有用户关联
        ServiceAssert.isFalse(
            hasUsers(role.getId()),
            "该角色下存在用户，无法删除"
        );
        
        // 删除角色权限关联
        rolePermissionService.lambdaUpdate()
                .eq(RolePermission::getRoleId, id)
                .remove();

        boolean result = super.removeById(id);
        if (result){
            // 更新缓存
            resourceCacheService.doCacheAll();
        }
        return result;
    }

    /**
     * 分配权限
     * 先删除原有权限，再添加新权限
     *
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     */
    @Override
    @Transactional
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        ServiceAssert.notNull(roleId, "角色ID不能为空");
        
        Role role = getById(roleId);
        ServiceAssert.notNull(role, "角色不存在");
        
        // 先删除原有权限
        rolePermissionService.lambdaUpdate()
                .eq(RolePermission::getRoleId, roleId)
                .remove();

        // 添加新权限
        if (Objects.nonNull(permissionIds) && !permissionIds.isEmpty()) {
            List<RolePermission> rolePermissions = permissionIds.stream()
                    .map(permissionId -> {
                        RolePermission rp = new RolePermission();
                        rp.setRoleId(roleId);
                        rp.setPermissionId(permissionId);
                        return rp;
                    })
                    .collect(Collectors.toList());
            ServiceAssert.state(
                    rolePermissionService.saveBatch(rolePermissions),
                    "分配权限失败"
            );
        }
        // 更新缓存
        resourceCacheService.doCacheAll();
    }

    /**
     * 获取角色权限ID列表
     *
     * @param roleId 角色ID
     * @return 权限ID列表
     */
    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        return rolePermissionService.lambdaQuery()
                .select(RolePermission::getPermissionId)
                .eq(RolePermission::getRoleId, roleId)
                .list()
                .stream()
                .map(RolePermission::getPermissionId)
                .collect(Collectors.toList());
    }

    /**
     * 更新角色的状态
     *
     * @param id 角色的唯一标识符，不可为空
     * @param status 新的状态，不可为空
     *
     * 此方法使用了@Transactional注解，表示整个方法在执行时会被视为一个事务
     * 如果在执行过程中发生异常，事务将会回滚，以保证数据的一致性
     */
    @Override
    @Transactional
    public void updateStatus(Long id, Status status) {
        // 确保角色ID不为空
        ServiceAssert.notNull(id, "角色ID不能为空");
        // 确保状态不为空
        ServiceAssert.notNull(status, "状态不能为空");

        // 先检查角色是否存在
        Role role = getById(id);
        ServiceAssert.notNull(role, "角色不存在");
        // 判断状态是否发生变化
        ServiceAssert.isFalse(
                role.getStatus().equals(status),
                String.format("角色已经是%s状态", status.getDesc())
        );
        // 更新角色状态
        role.setStatus(status);
        // 保存角色
        updateById(role, true);
    }

    /**
     * 判断指定的角色ID下是否有关联的用户
     *
     * @param roleId 角色ID
     * @return 如果有关联的用户返回true，否则返回false
     */
    @Override
    public boolean hasUsers(Long roleId) {
        // 使用Lambda表达式构建查询条件，检查是否存在用户关联指定的角色ID
        return userRoleService.lambdaQuery()
                .eq(UserRole::getRoleId, roleId)
                .exists();
    }

    /**
     * 根据角色编码查找角色
     *
     * @param code 角色编码
     * @return 角色信息
     */
    @Override
    public Role getByCode(String code) {
        if (StrUtil.isBlank(code)) {
            return null;
        }
        return getOne(Wrappers.lambdaQuery(Role.class).eq(Role::getCode, code));
    }

    /**
     * 根据角色编码为用户分配角色
     *
     * @param userId   用户ID
     * @param roleCode 角色编码
     */
    @Override
    public void assignRoleByCode(Long userId, String roleCode) {
        ServiceAssert.notNull(userId, "用户ID不能为空");
        ServiceAssert.notEmpty(roleCode, "角色编码不能为空");

        // 根据角色编码查找角色
        Role role = getByCode(roleCode);
        ServiceAssert.notNull(role, "角色编码[" + roleCode + "]对应的角色不存在");

        // 检查用户是否已经拥有该角色
        if (userRoleService.hasRole(userId, role.getId())) {
            log.info("用户[{}]已拥有角色[{}]，无需重复分配", userId, roleCode);
            return;
        }

        // 创建用户角色关联
        UserRole userRole = new UserRole(userId, role.getId());
        ServiceAssert.state(
                userRoleService.save(userRole),
                "为用户[" + userId + "]分配角色[" + roleCode + "]失败"
        );

        log.info("用户[{}]已成功分配角色[{}]", userId, roleCode);
    }
}