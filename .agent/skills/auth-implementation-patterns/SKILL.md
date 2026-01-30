---
name: auth-implementation-patterns
description: Build secure, scalable authentication and authorization systems using industry-standard patterns and modern best practices.
source: wshobson/agents
---

# Authentication & Authorization Implementation Patterns

Build secure, scalable authentication and authorization systems using industry-standard patterns and modern best practices.

## When to Use This Skill

- Implementing user authentication systems
- Securing REST or GraphQL APIs
- Adding OAuth2/social login
- Implementing role-based access control (RBAC)
- Designing session management
- Migrating authentication systems
- Debugging auth issues
- Implementing SSO or multi-tenancy

## Core Concepts

### 1. Authentication vs Authorization

**Authentication (AuthN): Who are you?**
- Verifying identity (username/password, OAuth, biometrics)
- Issuing credentials (sessions, tokens)
- Managing login/logout

**Authorization (AuthZ): What can you do?**
- Permission checking
- Role-based access control (RBAC)
- Resource ownership validation
- Policy enforcement

### 2. Authentication Strategies

**Session-Based:**
- Server stores session state
- Session ID in cookie
- Traditional, simple, stateful

**Token-Based (JWT):**
- Stateless, self-contained
- Scales horizontally
- Can store claims

**OAuth2/OpenID Connect:**
- Delegate authentication
- Social login (Google, GitHub)
- Enterprise SSO

## JWT Authentication (Spring Security)

### Pattern 1: JWT Implementation

```java
// JWT Token 工具类
@Component
public class JwtTokenUtil {
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.access-token-expire}")
    private Long accessTokenExpire;  // 15分钟
    
    @Value("${jwt.refresh-token-expire}")
    private Long refreshTokenExpire;  // 7天

    /**
     * 生成访问令牌
     */
    public String generateAccessToken(Long userId, String email, String role) {
        return Jwts.builder()
            .setSubject(userId.toString())
            .claim("email", email)
            .claim("role", role)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpire))
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    /**
     * 生成刷新令牌
     */
    public String generateRefreshToken(Long userId) {
        return Jwts.builder()
            .setSubject(userId.toString())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + refreshTokenExpire))
            .signWith(getRefreshSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    /**
     * 验证并解析令牌
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        } catch (ExpiredJwtException e) {
            throw new TokenExpiredException("令牌已过期");
        } catch (JwtException e) {
            throw new InvalidTokenException("无效的令牌");
        }
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}

// JWT 认证过滤器
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = jwtTokenUtil.parseToken(token);
            Long userId = Long.parseLong(claims.getSubject());
            
            UserDetails userDetails = userDetailsService.loadUserByUsername(userId.toString());
            UsernamePasswordAuthenticationToken authentication = 
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (TokenExpiredException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"令牌已过期\"}");
            return;
        }

        chain.doFilter(request, response);
    }
}
```

### Pattern 2: Refresh Token Flow

```java
@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final PasswordEncoder passwordEncoder;

    /**
     * 存储刷新令牌到数据库 (需要加密存储)
     */
    @Transactional
    public void storeRefreshToken(Long userId, String refreshToken) {
        RefreshToken entity = new RefreshToken();
        entity.setUserId(userId);
        entity.setTokenHash(passwordEncoder.encode(refreshToken));
        entity.setExpiresAt(LocalDateTime.now().plusDays(7));
        entity.setCreatedAt(LocalDateTime.now());
        refreshTokenRepository.save(entity);
    }

    /**
     * 刷新访问令牌
     */
    @Transactional
    public TokenResponse refreshAccessToken(String refreshToken) {
        // 验证刷新令牌
        Claims claims;
        try {
            claims = jwtTokenUtil.parseRefreshToken(refreshToken);
        } catch (Exception e) {
            throw new InvalidTokenException("无效的刷新令牌");
        }

        Long userId = Long.parseLong(claims.getSubject());

        // 检查数据库中是否存在
        RefreshToken storedToken = refreshTokenRepository.findValidByUserId(userId)
            .orElseThrow(() -> new InvalidTokenException("刷新令牌不存在或已过期"));

        // 获取用户
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("用户不存在"));

        // 生成新的访问令牌
        String accessToken = jwtTokenUtil.generateAccessToken(
            user.getId(), user.getEmail(), user.getRole()
        );

        return new TokenResponse(accessToken, refreshToken);
    }

    /**
     * 撤销刷新令牌 (注销)
     */
    @Transactional
    public void revokeRefreshToken(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    /**
     * 撤销所有设备的令牌
     */
    @Transactional
    public void revokeAllUserTokens(Long userId) {
        refreshTokenRepository.deleteAllByUserId(userId);
    }
}

// AuthController
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/refresh")
    public R<TokenResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        TokenResponse tokens = refreshTokenService.refreshAccessToken(request.getRefreshToken());
        return R.ok(tokens);
    }

    @PostMapping("/logout")
    public R<Void> logout(@AuthenticationPrincipal UserDetails user) {
        refreshTokenService.revokeRefreshToken(Long.parseLong(user.getUsername()));
        return R.ok();
    }
}
```

## Authorization Patterns

### Pattern 1: Role-Based Access Control (RBAC)

```java
// 角色枚举
public enum Role {
    USER("user"),
    MODERATOR("moderator"),
    ADMIN("admin");

    private final String value;
}

// 角色层级
@Component
public class RoleHierarchyService {
    private static final Map<Role, Set<Role>> ROLE_HIERARCHY = Map.of(
        Role.ADMIN, Set.of(Role.ADMIN, Role.MODERATOR, Role.USER),
        Role.MODERATOR, Set.of(Role.MODERATOR, Role.USER),
        Role.USER, Set.of(Role.USER)
    );

    public boolean hasRole(Role userRole, Role requiredRole) {
        return ROLE_HIERARCHY.getOrDefault(userRole, Set.of()).contains(requiredRole);
    }
}

// Spring Security 配置
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(auth -> auth
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers("/api/moderator/**").hasAnyRole("ADMIN", "MODERATOR")
                .anyRequest().authenticated()
            )
            .build();
    }
}

// 方法级权限
@RestController
@RequestMapping("/api/users")
public class UserController {

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<Void> deleteUser(@PathVariable Long id) {
        // 只有管理员可以删除用户
        userService.delete(id);
        return R.ok();
    }
}
```

### Pattern 2: Permission-Based Access Control

```java
// 权限枚举
public enum Permission {
    READ_USERS("read:users"),
    WRITE_USERS("write:users"),
    DELETE_USERS("delete:users"),
    READ_POSTS("read:posts"),
    WRITE_POSTS("write:posts");
}

// 角色-权限映射
@Component
public class PermissionService {
    private static final Map<Role, Set<Permission>> ROLE_PERMISSIONS = Map.of(
        Role.USER, Set.of(Permission.READ_POSTS, Permission.WRITE_POSTS),
        Role.MODERATOR, Set.of(Permission.READ_POSTS, Permission.WRITE_POSTS, Permission.READ_USERS),
        Role.ADMIN, new HashSet<>(Arrays.asList(Permission.values()))
    );

    public boolean hasPermission(Role userRole, Permission permission) {
        return ROLE_PERMISSIONS.getOrDefault(userRole, Set.of()).contains(permission);
    }
}

// 自定义权限注解
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {
    Permission[] value();
}

// 权限 AOP 切面
@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {
    private final PermissionService permissionService;

    @Around("@annotation(requirePermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, 
                                  RequirePermission requirePermission) throws Throwable {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetails user = (UserDetails) auth.getPrincipal();
        Role userRole = getUserRole(user);

        for (Permission permission : requirePermission.value()) {
            if (!permissionService.hasPermission(userRole, permission)) {
                throw new AccessDeniedException("权限不足");
            }
        }

        return joinPoint.proceed();
    }
}

// 使用示例
@GetMapping("/api/users")
@RequirePermission(Permission.READ_USERS)
public R<List<UserVO>> listUsers() {
    return R.ok(userService.list());
}
```

## Security Best Practices

### Pattern 1: Password Security

```java
@Component
public class PasswordService {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    /**
     * 密码强度验证
     */
    public void validatePassword(String password) {
        if (password.length() < 12) {
            throw new WeakPasswordException("密码至少需要12个字符");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new WeakPasswordException("密码需要包含大写字母");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new WeakPasswordException("密码需要包含小写字母");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new WeakPasswordException("密码需要包含数字");
        }
        if (!password.matches(".*[^A-Za-z0-9].*")) {
            throw new WeakPasswordException("密码需要包含特殊字符");
        }
    }

    /**
     * 加密密码
     */
    public String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }

    /**
     * 验证密码
     */
    public boolean verifyPassword(String rawPassword, String hashedPassword) {
        return passwordEncoder.matches(rawPassword, hashedPassword);
    }
}
```

### Pattern 2: Rate Limiting

```java
// 使用 Redis 实现登录限流
@Component
@RequiredArgsConstructor
public class LoginRateLimiter {
    private final StringRedisTemplate redisTemplate;

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MINUTES = 15;

    /**
     * 检查是否被限流
     */
    public void checkRateLimit(String email) {
        String key = "login:attempts:" + email;
        String attempts = redisTemplate.opsForValue().get(key);

        if (attempts != null && Integer.parseInt(attempts) >= MAX_ATTEMPTS) {
            throw new TooManyRequestsException("登录尝试过多，请15分钟后重试");
        }
    }

    /**
     * 记录失败尝试
     */
    public void recordFailedAttempt(String email) {
        String key = "login:attempts:" + email;
        Long attempts = redisTemplate.opsForValue().increment(key);
        if (attempts == 1) {
            redisTemplate.expire(key, WINDOW_MINUTES, TimeUnit.MINUTES);
        }
    }

    /**
     * 登录成功后清除记录
     */
    public void clearAttempts(String email) {
        String key = "login:attempts:" + email;
        redisTemplate.delete(key);
    }
}
```

## Best Practices

1. **Never Store Plain Passwords**: Always hash with bcrypt/argon2
2. **Use HTTPS**: Encrypt data in transit
3. **Short-Lived Access Tokens**: 15-30 minutes max
4. **Secure Cookies**: httpOnly, secure, sameSite flags
5. **Validate All Input**: Email format, password strength
6. **Rate Limit Auth Endpoints**: Prevent brute force attacks
7. **Implement CSRF Protection**: For session-based auth
8. **Rotate Secrets Regularly**: JWT secrets, session secrets
9. **Log Security Events**: Login attempts, failed auth
10. **Use MFA When Possible**: Extra security layer

## Common Pitfalls

- **Weak Passwords**: Enforce strong password policies
- **JWT in localStorage**: Vulnerable to XSS, use httpOnly cookies
- **No Token Expiration**: Tokens should expire
- **Client-Side Auth Checks Only**: Always validate server-side
- **Insecure Password Reset**: Use secure tokens with expiration
- **No Rate Limiting**: Vulnerable to brute force
- **Trusting Client Data**: Always validate on server

## Resources

- [OWASP Authentication Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html)
- [JWT Best Practices](https://datatracker.ietf.org/doc/html/rfc8725)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
