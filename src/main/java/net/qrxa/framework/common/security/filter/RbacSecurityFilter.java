package net.qrxa.framework.common.security.filter;

import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.security.component.RbacPermissionChecker;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

/**
 * RBAC权限过滤器，用于检查用户是否具有访问请求资源的权限
 * 该过滤器继承自OncePerRequestFilter，保证对每个请求只执行一次过滤操作
 */
@Component
@RequiredArgsConstructor
public class RbacSecurityFilter extends OncePerRequestFilter {

    // 权限检查器，用于具体执行权限检查逻辑
    private final RbacPermissionChecker permissionChecker;

    /**
     * 执行实际的过滤逻辑
     *
     * @param request HttpServletRequest对象，包含请求相关的信息
     * @param response HttpServletResponse对象，用于向客户端发送响应
     * @param chain FilterChain对象，用于将请求传递给下一个过滤器或目标资源
     * @throws ServletException 如果过滤过程中发生Servlet相关的异常
     * @throws IOException 如果过滤过程中发生I/O相关的异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                  HttpServletResponse response,
                                  FilterChain chain) throws ServletException, IOException {
        // 获取当前请求的认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 如果认证信息存在且用户已通过身份验证
        if (Objects.nonNull(authentication) && authentication.isAuthenticated()) {
            // 检查用户是否具有访问当前请求资源的权限
            boolean hasPermission = permissionChecker.hasPermission(request, authentication);
            // 如果没有权限，返回403错误码，并终止请求处理
            if (!hasPermission) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "没有访问权限");
                return;
            }
        }

        // 如果用户具有权限或未进行身份验证（如公开资源），继续执行请求
        chain.doFilter(request, response);
    }
}
