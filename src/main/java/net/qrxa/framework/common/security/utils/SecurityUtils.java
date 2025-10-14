package net.qrxa.framework.common.security.utils;

import net.qrxa.framework.common.security.entity.LoginUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Objects;

/**
 * 安全工具类
 * 提供获取当前登录用户信息的工具方法
 * 
 * @date 2024/01/01
 */
public class SecurityUtils {

    /**
     * 创建并返回一个BCryptPasswordEncoder实例
     * 用于对密码进行加密和比对，加密方式为BCrypt强哈希算法
     *
     * @return BCryptPasswordEncoder实例，用于处理密码加密和验证
     */
    public static BCryptPasswordEncoder getPasswordEncoder(){
        return new BCryptPasswordEncoder();
    }

    public static void main(String[] args) {
        String password = "123456";
        String encodedPassword = getPasswordEncoder().encode(password);
        System.out.println(encodedPassword);
    }

    /**
     * 获取当前登录用户ID
     *
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    /**
     * 获取当前登录用户信息
     *
     * @return 用户信息
     */
    public static LoginUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (Objects.nonNull(authentication) && authentication.getPrincipal() instanceof LoginUser) {
            return (LoginUser) authentication.getPrincipal();
        }
        throw new IllegalStateException("当前用户未登录");
    }

    /**
     * 判断当前用户是否为管理员
     *
     * @return 是否为管理员
     */
    public static boolean isAdmin() {
        LoginUser user = getCurrentUser();
        return Objects.nonNull(user) && Objects.nonNull(user.getIsAdmin()) && user.getIsAdmin();
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名
     */
    public static String getCurrentUsername() {
        return getCurrentUser().getUsername();
    }

}