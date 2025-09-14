package net.qrxa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.UserRoleMapper;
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

}