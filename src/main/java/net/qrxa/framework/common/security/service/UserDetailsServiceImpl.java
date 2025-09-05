package net.qrxa.framework.common.security.service;

import net.qrxa.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security用户详情服务实现类
 * 提供用户认证和权限查询功能
 * 
 * @date 2024/01/01
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserService userService;

    /**
     * 根据用户名加载用户详情
     * 此方法覆写自UserDetailsService接口，用于Spring Security框架中认证用户
     * 它通过用户名获取用户的信息，包括密码和权限等
     *
     * @param username 用户名，用于唯一标识一个用户
     * @return UserDetails对象，包含用户的安全相关信息，如密码和权限
     * @throws UsernameNotFoundException 当找不到对应用户名的用户时抛出此异常
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userService.getUserByUsername(username);
    }
} 