package net.qrxa.framework.common.utils;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.security.service.JwtBlacklistService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Token工具类
 * 用于管理用户token的存储、验证和删除
 *
 * @date 2024/01/11
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Getter
public class TokenUtil {

    @Value("${qrxa.jwt.expiration}")
    private Long expiration;

    @Value("${qrxa.jwt.refresh-expiration}")
    private Long refreshExpiration;

    @Value("${qrxa.jwt.token-type:Bearer}")
    private String tokenType;

    private final StringRedisTemplate redisTemplate;
    private final JwtUtil jwtUtil;
    private final JwtBlacklistService jwtBlacklistService;

    private static final String TOKEN_KEY_PREFIX = "token:";
    private static final String REFRESH_TOKEN_KEY_PREFIX = "refresh_token:";
    private static final String USER_TOKENS_KEY_PREFIX = "user:tokens:";
    private static final String USER_REFRESH_TOKENS_KEY_PREFIX = "user:refresh_tokens:";

    // 定义请求头名称和Bearer前缀
    private static final String AUTHORIZATION_HEADER = "authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    /**
     * 创建并存储token
     *
     * @param username 用户名
     * @return token
     */
    public String createToken(String username) {
        // 生成JWT令牌
        String token = jwtUtil.generateToken(username, expiration);
        // 获取过期时间(秒)
        long exp = expiration / 1000;

        // 存储token
        storeToken(username, token, exp);

        return token;
    }

    /**
     * 创建并存储刷新token
     *
     * @param username 用户名
     * @return 刷新token
     */
    public String createRefreshToken(String username) {
        // 生成刷新JWT令牌
        String refreshToken = jwtUtil.generateRefreshToken(username, refreshExpiration);
        // 获取过期时间(秒)
        long exp = refreshExpiration / 1000;

        // 存储刷新token
        storeRefreshToken(username, refreshToken, exp);

        return refreshToken;
    }

    /**
     * 存储token
     *
     * @param username 用户名
     * @param token JWT token
     * @param expiration 过期时间(秒)
     */
    private void storeToken(String username, String token, long expiration) {
        String tokenKey = TOKEN_KEY_PREFIX + token;
        String userTokensKey = USER_TOKENS_KEY_PREFIX + username;

        // 存储token与用户的映射
        redisTemplate.opsForValue().set(tokenKey, username, expiration, TimeUnit.SECONDS);
        // 存储用户的token集合
        redisTemplate.opsForSet().add(userTokensKey, token);
        redisTemplate.expire(userTokensKey, expiration, TimeUnit.SECONDS);
    }

    /**
     * 存储刷新token
     *
     * @param username 用户名
     * @param refreshToken 刷新JWT token
     * @param expiration 过期时间(秒)
     */
    private void storeRefreshToken(String username, String refreshToken, long expiration) {
        String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + refreshToken;
        String userRefreshTokensKey = USER_REFRESH_TOKENS_KEY_PREFIX + username;

        // 存储刷新token与用户的映射
        redisTemplate.opsForValue().set(refreshTokenKey, username, expiration, TimeUnit.SECONDS);
        // 存储用户的刷新token集合
        redisTemplate.opsForSet().add(userRefreshTokensKey, refreshToken);
        redisTemplate.expire(userRefreshTokensKey, expiration, TimeUnit.SECONDS);
    }

    /**
     * 验证token是否有效
     *
     * @param token JWT token
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        String tokenKey = TOKEN_KEY_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(tokenKey));
    }

    /**
     * 验证刷新token是否有效
     *
     * @param refreshToken 刷新JWT token
     * @return 是否有效
     */
    public boolean validateRefreshToken(String refreshToken) {
        String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + refreshToken;
        return Boolean.TRUE.equals(redisTemplate.hasKey(refreshTokenKey)) && jwtUtil.isRefreshToken(refreshToken);
    }

    /**
     * 使用刷新token获取新的访问token和刷新token
     * 实现刷新令牌轮换：每次使用刷新令牌时，生成新的访问令牌和刷新令牌
     *
     * @param refreshToken 刷新token
     * @return 包含新的访问token、刷新token及其过期时间的AuthToken对象，如果刷新token无效则返回null
     */
    public AuthToken refreshTokens(String refreshToken) {
        // 验证刷新token是否有效
        if (!validateRefreshToken(refreshToken)) {
            log.warn("刷新token无效或已过期");
            return null;
        }

        try {
            // 从刷新token获取用户名
            String username = jwtUtil.getUsernameFromToken(refreshToken);

            // 将旧的刷新token失效
            removeRefreshToken(username, refreshToken);

            // 生成新的访问token和刷新token
            String newAccessToken = createToken(username);
            String newRefreshToken = createRefreshToken(username);

            // 计算令牌过期时间（秒）
            Long expiresIn = expiration / 1000;
            Long refreshExpiresIn = refreshExpiration / 1000;

            log.info("用户[{}]刷新令牌成功，已创建新的访问令牌和刷新令牌", username);

            return new AuthToken(newAccessToken, newRefreshToken, expiresIn, refreshExpiresIn, tokenType);
        } catch (Exception e) {
            log.error("刷新令牌失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 使用刷新token获取新的访问token
     * 兼容旧版本的方法，新代码应使用refreshTokens方法
     *
     * @param refreshToken 刷新token
     * @return 新的访问token，如果刷新token无效则返回null
     * @deprecated 请使用 {@link #refreshTokens(String)} 方法代替
     */
    @Deprecated
    public String refreshAccessToken(String refreshToken) {
        // 验证刷新token是否有效
        if (!validateRefreshToken(refreshToken)) {
            log.warn("刷新token无效或已过期");
            return null;
        }

        try {
            // 从刷新token获取用户名
            String username = jwtUtil.getUsernameFromToken(refreshToken);
            // 生成新的访问token
            return createToken(username);
        } catch (Exception e) {
            log.error("刷新访问token失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 处理用户登录（使用默认配置）
     * 默认允许多设备同时登录
     * 生成访问token和刷新token
     *
     * @param username 用户名
     * @return AuthToken对象，包含访问token和刷新token
     */
    public AuthToken processLogin(String username) {
        // 默认不启用单设备登录，允许多设备同时登录
        return processLogin(username, false);
    }

    /**
     * 处理用户登录
     * 生成访问token和刷新token
     *
     * @param username 用户名
     * @param singleDeviceLogin 是否启用单设备登录
     * @return AuthToken对象，包含访问token、刷新token及其过期时间
     */
    public AuthToken processLogin(String username, boolean singleDeviceLogin) {
        try {
            // 如果启用单设备登录，清除该用户之前的所有token
            if (singleDeviceLogin) {
                log.info("启用单设备登录，清除用户[{}]之前的所有token", username);
                clearUserTokens(username);
                clearUserRefreshTokens(username);
            }

            // 创建并存储新token
            String token = createToken(username);
            String refreshToken = createRefreshToken(username);
            log.info("用户[{}]登录成功，已创建新token和刷新token", username);

            // 计算令牌过期时间（秒）
            Long expiresIn = expiration / 1000;
            Long refreshExpiresIn = refreshExpiration / 1000;

            return new AuthToken(token, refreshToken, expiresIn, refreshExpiresIn, tokenType);
        } catch (Exception e) {
            log.error("处理用户[{}]登录时发生错误: {}", username, e.getMessage());
            throw new RuntimeException("处理用户登录token时发生错误", e);
        }
    }

    /**
     * 清除用户所有刷新token
     *
     * @param username 用户名
     */
    public void clearUserRefreshTokens(String username) {
        String userRefreshTokensKey = USER_REFRESH_TOKENS_KEY_PREFIX + username;

        // 获取用户所有刷新token
        Set<String> refreshTokens = redisTemplate.opsForSet().members(userRefreshTokensKey);
        if (Objects.nonNull(refreshTokens)) {
            // 删除所有刷新token
            refreshTokens.forEach(token -> redisTemplate.delete(REFRESH_TOKEN_KEY_PREFIX + token));
        }
        // 删除用户刷新token集合
        redisTemplate.delete(userRefreshTokensKey);
    }

    /**
     * 删除用户刷新token
     *
     * @param username 用户名
     * @param refreshToken 刷新JWT token
     */
    public void removeRefreshToken(String username, String refreshToken) {
        String refreshTokenKey = REFRESH_TOKEN_KEY_PREFIX + refreshToken;
        String userRefreshTokensKey = USER_REFRESH_TOKENS_KEY_PREFIX + username;

        // 删除刷新token
        redisTemplate.delete(refreshTokenKey);
        // 从用户刷新token集合中移除
        redisTemplate.opsForSet().remove(userRefreshTokensKey, refreshToken);
    }

    /**
     * 认证令牌包装类
     * 包含访问令牌、刷新令牌及其过期时间
     */
    public static class AuthToken {
        private final String accessToken;
        private final String refreshToken;
        private final Long expiresIn;
        private final Long refreshExpiresIn;
        private final String tokenType;

        /**
         * 创建认证令牌对象，包含访问令牌和刷新令牌
         *
         * @param accessToken 访问令牌
         * @param refreshToken 刷新令牌
         * @param tokenType 令牌类型
         */
        public AuthToken(String accessToken, String refreshToken, String tokenType) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.expiresIn = null;
            this.refreshExpiresIn = null;
            this.tokenType = tokenType;
        }

        /**
         * 创建认证令牌对象，包含访问令牌、刷新令牌及其过期时间
         *
         * @param accessToken 访问令牌
         * @param refreshToken 刷新令牌
         * @param expiresIn 访问令牌过期时间（秒）
         * @param refreshExpiresIn 刷新令牌过期时间（秒）
         * @param tokenType 令牌类型
         */
        public AuthToken(String accessToken, String refreshToken, Long expiresIn, Long refreshExpiresIn, String tokenType) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.expiresIn = expiresIn;
            this.refreshExpiresIn = refreshExpiresIn;
            this.tokenType = tokenType;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public String getRefreshToken() {
            return refreshToken;
        }

        public Long getExpiresIn() {
            return expiresIn;
        }

        public Long getRefreshExpiresIn() {
            return refreshExpiresIn;
        }

        public String getTokenType() {
            return tokenType;
        }
    }

    /**
     * 从HTTP请求中提取JWT令牌
     *
     * 该方法从请求头中获取名为"AUTHORIZATION_HEADER"的头信息，
     * 并检查其是否以"BEARER_PREFIX"开头，如果是，则返回去掉前缀后的令牌。
     *
     * @param request HTTP请求对象
     * @return 如果请求头包含有效的JWT令牌，则返回该令牌；否则返回null
     */
    public String getToken(HttpServletRequest request) {
        // 获取名为"authorization"的请求头
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        // 检查令牌是否以"Bearer "开头，并返回去掉前缀后的令牌
        if (Objects.nonNull(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    /**
     * 使Token失效
     * 该方法将处理完整的token失效流程：
     * 1. 将token加入黑名单
     * 2. 从Redis中删除token
     *
     * @param token JWT token
     * @param username 用户名
     * @return 是否成功使token失效
     */
    public boolean invalidateToken(String token, String username) {
        try {
            // 获取token过期时间
            Date expiration = jwtUtil.getExpirationDateFromToken(token);

            // 将token加入黑名单
            if (Objects.nonNull(expiration)) {
                jwtBlacklistService.addToBlacklist(token, expiration);
                log.info("Token已加入黑名单");
            }

            // 从Redis中删除token
            removeToken(username, token);

            return true;
        } catch (Exception e) {
            log.error("使Token失效时发生错误: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 使Token失效 (Http请求版本)
     * 该方法从请求中提取token信息并使其失效
     *
     * @param request HTTP请求
     * @param username 用户名
     * @return 是否成功使token失效
     */
    public boolean invalidateToken(HttpServletRequest request, String username) {
        String token = getToken(request);
        if (Objects.nonNull(token)) {
            return invalidateToken(token, username);
        }
        return false;
    }

    /**
     * 清除用户所有token
     *
     * @param username 用户名
     */
    public void clearUserTokens(String username) {
        String userTokensKey = USER_TOKENS_KEY_PREFIX + username;

        // 获取用户所有token
        Set<String> tokens = redisTemplate.opsForSet().members(userTokensKey);
        if (Objects.nonNull(tokens)) {
            // 删除所有token
            tokens.forEach(token -> redisTemplate.delete(TOKEN_KEY_PREFIX + token));
        }
        // 删除用户token集合
        redisTemplate.delete(userTokensKey);
    }

    /**
     * 从token中获取用户名
     *
     * @param token JWT token
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        return jwtUtil.getUsernameFromToken(token);
    }

    /**
     * 删除用户token
     *
     * @param username 用户名
     * @param token JWT token
     */
    public void removeToken(String username, String token) {
        String tokenKey = TOKEN_KEY_PREFIX + token;
        String userTokensKey = USER_TOKENS_KEY_PREFIX + username;

        // 删除token
        redisTemplate.delete(tokenKey);
        // 从用户token集合中移除
        redisTemplate.opsForSet().remove(userTokensKey, token);
    }
}