package net.qrxa.framework.common.security.entity;

import lombok.Data;
import net.qrxa.model.enums.Gender;
import net.qrxa.model.enums.Status;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * 登录用户信息
 * 实现Spring Security的UserDetails接口，用于封装认证用户信息
 *
 * @date 2024/01/01
 */
@Data
public class LoginUser implements UserDetails {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 性别
     */
    private Gender gender;

    /**
     * 状态
     */
    private Status status;

    /**
     * 是否管理员
     */
    private Boolean isAdmin;

    /**
     * 角色
     */
    private Collection<String> roles;

    /**
     * 授权
     */
    private Collection<GrantedAuthority> grantedAuthorities;

    /**
     * 获取用户权限列表
     *
     * @return 权限列表
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        grantedAuthorities = this.getRoles().stream().map(role -> new SimpleGrantedAuthority(role)).collect(Collectors.toList());
        return grantedAuthorities;
    }

    /**
     * 获取用户密码
     *
     * @return 密码
     */
    @Override
    public String getPassword() {
        return this.password;
    }

    /**
     * 获取用户名
     *
     * @return 用户名
     */
    @Override
    public String getUsername() {
        return this.username;
    }

    /**
     * 判断账户是否未过期
     *
     * 本方法始终返回true，表示账户永不过期
     * 这在系统中用于认证过程，确保账户状态始终有效
     *
     * @return 始终返回true，表示账户未过期
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * 判断账号是否未锁定
     * 
     * @return true-未锁定，false-已锁定
     */
    @Override
    public boolean isAccountNonLocked() {
        return !Status.LOCKED.equals(this.getStatus());
    }

    /**
     * 判断凭证是否未过期
     *
     * 此方法始终返回true，表示凭证永远不会过期
     * 这种设计可能适用于某些特定场景，例如：
     * 1. 系统中存在永不过期的超级管理员账户
     * 2. 特定测试或开发环境中，需要模拟凭证始终有效的情况
     *
     * 重要提示：在生产环境中，应谨慎使用此类方法，以避免安全风险
     *
     * @return 始终返回true，表示凭证未过期
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * 判断账号是否启用
     * 
     * @return true-启用，false-禁用
     */
    @Override
    public boolean isEnabled() {
        return this.getStatus().equals(Status.ENABLED);
    }
} 