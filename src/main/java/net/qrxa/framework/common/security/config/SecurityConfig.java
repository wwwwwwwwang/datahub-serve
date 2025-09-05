package net.qrxa.framework.common.security.config;

import net.qrxa.framework.properties.QrxaProperties;
import net.qrxa.framework.common.security.filter.JwtAuthenticationFilter;
import net.qrxa.framework.common.security.filter.RbacSecurityFilter;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.security.service.UserDetailsServiceImpl;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Spring Security安全配置类
 * 负责系统的安全认证和授权配置，包括：
 * 1. 认证管理器配置
 * 2. 密码加密器配置
 * 3. 安全过滤器链配置
 * 4. JWT token验证过滤器配置
 * 
 * @date 2024/01/01
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RbacSecurityFilter rbacSecurityFilter;
    private final QrxaProperties qrxaProperties;

    /**
     * 暴露认证管理器
     * 用于在其他组件中进行认证操作，例如：
     * 1. 用户登录认证
     * 2. OAuth2认证
     * 3. 其他自定义认证场景
     *
     * @return AuthenticationManager实例
     * @throws Exception 配置异常
     */
    @Override
    @Bean
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    /**
     * 配置认证管理器
     * 设置：
     * 1. 自定义的用户详情服务
     * 2. 密码加密器
     * 用于处理用户认证逻辑
     *
     * @param auth 认证管理器构建器
     * @throws Exception 配置异常
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
            .passwordEncoder(SecurityUtils.getPasswordEncoder());
    }

    /**
     * 配置安全过滤器链
     * 主要配置：
     * 1. CSRF防护（根据配置决定是否启用）
     * 2. Session管理（使用无状态会话）
     * 3. 请求授权规则
     * 4. JWT认证过滤器
     * 5. 异常处理
     * 6. CORS跨域支持
     *
     * @param http HTTP安全配置对象
     * @throws Exception 配置异常
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // 配置CSRF防护
        if (qrxaProperties.getSecurity().getCsrf().getEnabled()) {
            http.csrf();
        } else {
            http.csrf().disable();
        }
        
        // 配置CORS跨域
        if (qrxaProperties.getSecurity().getCors().getEnabled()) {
            http.cors();
        }
        
        http
            // 基于token，不需要session
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            // 设置认证规则
            .authorizeRequests()
            // 配置的白名单接口放行
            .antMatchers(qrxaProperties.getSecurity().getIgnore().toArray(new String[0])).permitAll()
            // 其他所有请求需要认证
            .anyRequest().authenticated()
            .and()
                // 添加JWT过滤器，在用户名密码认证过滤器之前
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            // 添加RBAC权限过滤器，在JWT过滤器之后
            .addFilterAfter(rbacSecurityFilter, JwtAuthenticationFilter.class);
    }

    /**
     * 配置CORS跨域源
     * 根据配置创建CORS配置源，支持自定义跨域策略
     *
     * @return CorsConfigurationSource对象
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // 设置允许的源
        String allowedOrigins = qrxaProperties.getSecurity().getCors().getAllowedOrigins();
        if ("*".equals(allowedOrigins)) {
            configuration.addAllowedOriginPattern("*");
        } else {
            for (String origin : allowedOrigins.split(",")) {
                configuration.addAllowedOrigin(origin.trim());
            }
        }
        
        // 设置允许的HTTP方法
        String allowedMethods = qrxaProperties.getSecurity().getCors().getAllowedMethods();
        for (String method : allowedMethods.split(",")) {
            configuration.addAllowedMethod(method.trim());
        }
        
        // 允许所有头信息
        configuration.addAllowedHeader("*");
        // 允许携带凭证
        configuration.setAllowCredentials(true);
        // 设置缓存时间
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
} 