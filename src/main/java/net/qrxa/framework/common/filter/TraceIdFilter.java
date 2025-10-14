package net.qrxa.framework.common.filter;

import net.qrxa.framework.common.security.entity.LoginUser;
import net.qrxa.framework.common.utils.ServletUtils;
import net.qrxa.framework.common.utils.TraceIdGenerator;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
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
import java.util.stream.Collectors;

/**
 * 日志链路过滤器
 * 为每个请求添加唯一的链路ID和用户上下文信息
 */
@Component
@Order(100)  // 在Security过滤器链(0)之后执行，确保能获取到认证信息
public class TraceIdFilter extends OncePerRequestFilter {

    public static final String TRACE_ID = "traceId";
    public static final String USERNAME = "username";
    public static final String ROLES = "roles";
    public static final String IP = "ip";
    public static final String URI = "uri";
    public static final String METHOD = "method";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                  FilterChain filterChain) throws ServletException, IOException {
        try {
            // 生成并设置链路ID
            String traceId = TraceIdGenerator.generateTraceId();
            MDC.put(TRACE_ID, traceId);
            // 添加到响应头，方便前端调试
            response.addHeader(TRACE_ID, traceId);

            // 安全地获取用户信息
            LoginUser user = null;
            try {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (Objects.nonNull(authentication) && authentication.getPrincipal() instanceof LoginUser) {
                    user = (LoginUser) authentication.getPrincipal();
                }
            } catch (Exception e) {
                // 忽略异常，使用默认值
            }

            // 设置用户信息，使用安全的默认值
            String username = Objects.nonNull(user) ? user.getUsername() : "anonymous";
            String roles = Objects.nonNull(user) && Objects.nonNull(user.getRoles()) ?
                    user.getRoles().stream().collect(Collectors.joining(",")) :
                         "-";
            
            // 设置请求信息
            String ip = ServletUtils.getClientIP(request);
            String uri = request.getRequestURI();
            String method = request.getMethod();

            // 添加到MDC
            MDC.put(USERNAME, username);
            MDC.put(ROLES, roles);
            MDC.put(IP, ip);
            MDC.put(URI, uri);
            MDC.put(METHOD, method);
            
            filterChain.doFilter(request, response);
        } finally {
            // 清理MDC
            MDC.remove(TRACE_ID);
            MDC.remove(USERNAME);
            MDC.remove(ROLES);
            MDC.remove(IP);
            MDC.remove(URI);
            MDC.remove(METHOD);
        }
    }
}