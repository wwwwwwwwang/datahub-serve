package net.qrxa.framework.common.security.filter;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.security.service.JwtBlacklistService;
import net.qrxa.framework.common.utils.TokenUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * JWT认证过滤器
 * 用于处理JWT token的认证
 *
 * @date 2024/01/01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenUtil tokenUtil;
    private final UserDetailsService userDetailsService;
    private final JwtBlacklistService jwtBlacklistService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> result = new HashMap<>();
        result.put("code", HttpStatus.UNAUTHORIZED.value());
        result.put("msg", message);

        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 执行实际的过滤逻辑
     *
     * @param request 用于获取请求信息和头部信息，包括JWT token
     * @param response 用于向客户端返回信息
     * @param chain 过滤链，用于将请求传递给下一个过滤器或目标资源
     *
     * 此方法负责从HTTP请求中提取JWT token，验证其有效性，并将用户信息添加到SecurityContext中
     * 如果token有效，它会从token中获取用户名，加载用户详细信息，并使用这些信息更新SecurityContext
     * 如果token无效或不存在，请求将不做任何处理直接传递给链中的下一个元素
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain) throws IOException {
        try {
            // 从请求中获取JWT token
            String token = tokenUtil.getToken(request);
            String username = null;

            if (StrUtil.isNotBlank(token)) {
                // 检查token是否在黑名单中
                if (jwtBlacklistService.isBlacklisted(token)) {
                    log.warn("Token在黑名单中");
                    sendErrorResponse(response, "Token已失效，请重新登录");
                    return;
                }
                
                // 验证token是否存在且有效
                if (!tokenUtil.validateToken(token)) {
                    log.warn("Token无效或已过期");
                    sendErrorResponse(response, "Token无效或已过期");
                    return;
                }

                try {
                    username = tokenUtil.getUsernameFromToken(token);
                } catch (ExpiredJwtException e) {
                    log.warn("Token已过期");
                    // 清除过期的token
                    if (Objects.nonNull(username)) {
                        tokenUtil.removeToken(username, token);
                    }
                    sendErrorResponse(response, "Token已过期");
                    return;
                } catch (Exception e) {
                    log.error("Token解析失败", e);
                    sendErrorResponse(response, "Token解析失败");
                    return;
                }
            }

            // 验证token
            if (Objects.nonNull(username) && Objects.isNull(SecurityContextHolder.getContext().getAuthentication())) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, "N/A", userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

            // 将请求传递给链中的下一个元素
            chain.doFilter(request, response);
        } catch (Exception e) {
            log.error("无法设置用户认证", e);
            sendErrorResponse(response, "认证失败");
        }
    }
} 