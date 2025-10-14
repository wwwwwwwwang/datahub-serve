package net.qrxa.framework.common.security.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.cache.service.ResourceCacheService;
import net.qrxa.framework.properties.QrxaProperties;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class RbacPermissionChecker {

    private final ResourceCacheService resourceCacheService;
    private final QrxaProperties.Security securityProperties;

    /**
     * 检查用户是否有权限执行特定的请求
     * 
     * 实现思路：
     * 1. 从缓存服务获取最新的权限配置
     * 2. 检查请求路径是否在白名单中
     * 3. 匹配请求路径和方法所需的角色
     * 4. 验证用户是否拥有所需角色
     * 
     * 权限检查流程：
     * 1. 白名单路径直接放行
     * 2. 未配置权限的路径拒绝访问
     * 3. 用户必须具备所需角色之一
     * 
     * @param request HTTP请求对象，包含请求路径和方法等信息
     * @param authentication 认证对象，包含用户信息和权限
     * @return 如果用户有权限执行请求，则返回true；否则返回false
     */
    public boolean hasPermission(HttpServletRequest request, Authentication authentication) {
        // 从缓存服务获取权限配置（现在包含了版本检查和按需加载机制）
        Map<String, Set<String>> resourceRoles = resourceCacheService.getResourceRoles();
        
        // 如果获取不到权限配置，记录错误并拒绝访问
        if (Objects.isNull(resourceRoles) || resourceRoles.isEmpty()) {
            log.error("无法获取权限配置");
            return false;
        }

        // 获取请求路径和方法
        String requestPath = request.getRequestURI();
        String requestMethod = request.getMethod();

        // 1. 检查白名单
        if (isWhiteListUrl(requestPath)) {
            log.debug("请求 {} 在白名单中，允许访问", requestPath);
            return true;
        }

        // 检查URL匹配的权限
        Set<String> requiredRoles = null;
        for (Map.Entry<String, Set<String>> entry : resourceRoles.entrySet()) {
            // 分割权限配置的键，以获取请求方法和URL模式
            String[] methodAndPattern = entry.getKey().split(":");
            String pattern = methodAndPattern.length > 1 ? methodAndPattern[1] : methodAndPattern[0];
            String method = methodAndPattern.length > 1 ? methodAndPattern[0] : "*";

            // 创建AntPathRequestMatcher对象，用于匹配URL模式
            AntPathRequestMatcher matcher = new AntPathRequestMatcher(pattern);
            // 如果请求匹配URL模式和请求方法，则获取所需的权限角色
            if (matcher.matches(request) &&
                ("*".equals(method) || method.equalsIgnoreCase(requestMethod))) {
                requiredRoles = entry.getValue();
                break;
            }
        }
        log.info("请求方法: {} 需要的角色: {} 当前用户权限: {}", 
            String.format("%s:%s", requestMethod, requestPath), 
            requiredRoles, 
            authentication.getAuthorities());

        // 如果没有找到匹配的权限配置，拒绝访问
        if (Objects.isNull(requiredRoles) || requiredRoles.isEmpty()) {
            log.warn("请求 {}:{} 未配置权限", requestMethod, requestPath);
            return false;
        }

        // 检查用户是否拥有所需角色
        for (String requiredRole : requiredRoles) {
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                // 如果用户拥有所需的权限角色，则允许访问
                if (requiredRole.equals(authority.getAuthority())) {
                    return true;
                }
            }
        }

        // 如果用户没有所需的权限角色，记录警告日志并拒绝访问
        log.warn("用户 {} 没有访问 {} {} 的权限", 
            authentication.getName(), requestMethod, requestPath);
        return false;
    }

    /**
     * 检查请求路径是否在白名单中
     * 
     * 实现思路：
     * 1. 遍历配置的白名单路径模式
     * 2. 使用AntPathMatcher进行路径匹配
     * 3. 匹配成功则记录日志并返回true
     * 
     * @param requestURI 请求路径
     * @return 如果在白名单中返回true，否则返回false
     */
    private boolean isWhiteListUrl(String requestURI) {
        return securityProperties.getIgnore().stream()
                .anyMatch(pattern -> {
                    boolean matches = new AntPathMatcher().match(pattern, requestURI);
                    if (matches) {
                        log.debug("URL {} 匹配白名单模式 {}", requestURI, pattern);
                    }
                    return matches;
                });
    }
} 