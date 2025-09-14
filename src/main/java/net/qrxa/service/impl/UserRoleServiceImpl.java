package net.qrxa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.UserRoleMapper;
import net.qrxa.model.entity.Role;
import net.qrxa.model.entity.UserRole;
import net.qrxa.service.RoleService;
import net.qrxa.service.UserRoleService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl extends BaseServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {

    private final RoleService roleService;


    @Override
    public List<Long> getUserRolesByUserId(Long userId) {
        // 获取当前用户已分配的角色
        LambdaQueryWrapper<UserRole> queryWrapper = Wrappers.lambdaQuery(UserRole.class).eq(UserRole::getUserId, userId);   
        List<UserRole> userRoles = list(queryWrapper);
        return userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toList());
    }

    /**
     * 判断用户是否拥有某个角色
     *
     * @param userId
     * @param roleId
     * @return
     */
    @Override
    public boolean hasRole(Long userId, Long roleId) {
        return isExist(Wrappers.lambdaQuery(UserRole.class).eq(UserRole::getUserId, userId).eq(UserRole::getRoleId, roleId));
    }

    /**
     * 根据角色编码为用户分配角色
     *
     * @param userId   用户ID
     * @param roleCode 角色编码
     * @return 是否分配成功
     */
    @Override
    public boolean assignRoleByCode(Long userId, String roleCode) {
        if (userId == null || roleCode == null || roleCode.trim().isEmpty()) {
            log.warn("用户ID或角色编码为空，无法分配角色");
            return false;
        }

        try {
            // 根据角色编码查找角色
            Role role = roleService.getByCode(roleCode);
            if (role == null) {
                log.warn("角色编码[{}]对应的角色不存在，用户[{}]未分配角色", roleCode, userId);
                return false;
            }

            // 检查用户是否已经拥有该角色
            if (hasRole(userId, role.getId())) {
                log.info("用户[{}]已拥有角色[{}]，无需重复分配", userId, roleCode);
                return true;
            }

            // 创建用户角色关联
            UserRole userRole = new UserRole(userId, role.getId());
            boolean saved = save(userRole);

            if (saved) {
                log.info("用户[{}]已成功分配角色[{}]", userId, roleCode);
                return true;
            } else {
                log.error("用户[{}]分配角色[{}]失败", userId, roleCode);
                return false;
            }
        } catch (Exception e) {
            log.error("为用户[{}]分配角色[{}]时发生异常", userId, roleCode, e);
            return false;
        }
    }
} 