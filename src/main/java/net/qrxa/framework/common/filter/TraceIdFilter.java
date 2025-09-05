package net.qrxa.framework.common.filter;

import net.qrxa.framework.common.utils.TraceIdGenerator;
import net.qrxa.framework.common.security.entity.LoginUser;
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
import java.net.InetAddress;
import java.net.UnknownHostException;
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
                if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
                    user = (LoginUser) authentication.getPrincipal();
                }
            } catch (Exception e) {
                // 忽略异常，使用默认值
            }

            // 设置用户信息，使用安全的默认值
            String username = user != null ? user.getUsername() : "anonymous";
            String roles = user != null && user.getRoles() != null ?
                    user.getRoles().stream().collect(Collectors.joining(",")) :
                         "-";
            
            // 设置请求信息
            String ip = getClientIP(request);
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

    /**
     * 获取客户端IP地址
     */
    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
            if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip)) {
                try {
                    InetAddress inet = InetAddress.getLocalHost();
                    ip = inet.getHostAddress();
                } catch (UnknownHostException e) {
                    ip = "127.0.0.1";
                }
            }
        }
        return ip;
    }
} 