package net.qrxa.framework.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 提供JWT令牌的生成、解析和验证功能
 *
 * @date 2024/01/01
 */
@Slf4j
@Component
public class JwtUtil {

    @Value("${qrxa.jwt.secret}")
    private String secret;

    private JWTSigner signer;

    private static final String USERNAME_KEY = "username";
    private static final String CREATED_KEY = "created";
    private static final String EXPIRATION_KEY = "exp";
    private static final String TOKEN_TYPE_KEY = "type";
    private static final String ACCESS_TOKEN = "access";
    private static final String REFRESH_TOKEN = "refresh";

    @PostConstruct
    public void init() {
        signer = JWTSignerUtil.hs256(secret.getBytes());
    }

    /**
     * 生成JWT令牌
     *
     * @param username 用户名
     * @param expiration 有效期
     * @return JWT令牌
     */
    public String generateToken(String username, Long expiration) {
        return generateToken(username, expiration, ACCESS_TOKEN);
    }

    /**
     * 生成JWT令牌
     *
     * @param username 用户名
     * @param expiration 有效期
     * @param tokenType 令牌类型
     * @return JWT令牌
     */
    public String generateToken(String username, Long expiration, String tokenType) {
        ServiceAssert.notEmpty(username, "用户名不能为空");

        Date now = new Date();
        Date expirationDate = DateUtil.offsetMillisecond(now, expiration.intValue());

        Map<String, Object> payload = new HashMap<>(4);
        payload.put(USERNAME_KEY, username);
        payload.put(CREATED_KEY, now);
        payload.put(EXPIRATION_KEY, expirationDate);
        payload.put(TOKEN_TYPE_KEY, tokenType);

        try {
            return JWTUtil.createToken(payload, signer);
        } catch (Exception e) {
            log.error("生成JWT令牌失败", e);
            throw new ServiceException(ErrorCode.INTERNAL_SERVER_ERROR.code(), "生成JWT令牌失败");
        }
    }

    /**
     * 生成刷新令牌
     *
     * @param username 用户名
     * @param refreshExpiration 刷新令牌有效期
     * @return 刷新JWT令牌
     */
    public String generateRefreshToken(String username, Long refreshExpiration) {
        return generateToken(username, refreshExpiration, REFRESH_TOKEN);
    }

    /**
     * 从JWT令牌中获取用户名
     *
     * @param token JWT令牌
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        ServiceAssert.notEmpty(token, "JWT令牌不能为空");

        try {
            JWT jwt = JWTUtil.parseToken(token);
            ServiceAssert.notNull(jwt, "无效的JWT令牌");

            String username = (String) jwt.getPayload(USERNAME_KEY);
            ServiceAssert.notEmpty(username, "JWT令牌中未包含用户名");

            return username;
        } catch (Exception e) {
            log.error("从JWT令牌中获取用户名失败: {}", e.getMessage());
            throw new ServiceException(ErrorCode.INVALID_TOKEN.code(), "无效的JWT令牌");
        }
    }

    /**
     * 验证JWT令牌
     *
     * @param token JWT令牌
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        ServiceAssert.notEmpty(token, "JWT令牌不能为空");

        try {
            JWT jwt = JWTUtil.parseToken(token);
            ServiceAssert.notNull(jwt, "无效的JWT令牌");

            // 验证签名
            if (!jwt.verify(signer)) {
                log.warn("JWT令牌签名无效: {}", token);
                return false;
            }

            // 验证过期时间
            Date expiration = jwt.getPayload().getClaimsJson().getDate(EXPIRATION_KEY);
            if (expiration == null || expiration.before(new Date())) {
                log.warn("JWT令牌已过期: {}", token);
                return false;
            }

            return true;
        } catch (Exception e) {
            log.error("验证JWT令牌失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 从JWT令牌中获取过期时间
     *
     * @param token JWT令牌
     * @return 过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        ServiceAssert.notEmpty(token, "JWT令牌不能为空");

        try {
            JWT jwt = JWTUtil.parseToken(token);
            ServiceAssert.notNull(jwt, "无效的JWT令牌");

            return jwt.getPayload().getClaimsJson().getDate(EXPIRATION_KEY);
        } catch (Exception e) {
            log.error("从JWT令牌中获取过期时间失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 刷新JWT令牌
     *
     * @param token 原JWT令牌
     * @param expiration 有效期
     * @return 新JWT令牌
     */
    public String refreshToken(String token, Long expiration) {
        ServiceAssert.notEmpty(token, "JWT令牌不能为空");

        if (!validateToken(token)) {
            throw new ServiceException(ErrorCode.INVALID_TOKEN.code(), "无效的JWT令牌");
        }

        try {
            String username = getUsernameFromToken(token);
            return generateToken(username, expiration);
        } catch (Exception e) {
            log.error("刷新JWT令牌失败: {}", e.getMessage());
            throw new ServiceException(ErrorCode.INTERNAL_SERVER_ERROR.code(), "刷新JWT令牌失败");
        }
    }

    /**
     * 判断令牌是否为刷新令牌
     *
     * @param token JWT令牌
     * @return 是否为刷新令牌
     */
    public boolean isRefreshToken(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            if (jwt == null) {
                return false;
            }
            String tokenType = jwt.getPayload().getClaimsJson().getStr(TOKEN_TYPE_KEY);
            return REFRESH_TOKEN.equals(tokenType);
        } catch (Exception e) {
            log.warn("JWT令牌类型验证失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 判断令牌是否为访问令牌
     *
     * @param token JWT令牌
     * @return 是否为访问令牌
     */
    public boolean isAccessToken(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            if (jwt == null) {
                return false;
            }
            String tokenType = jwt.getPayload().getClaimsJson().getStr(TOKEN_TYPE_KEY);
            return ACCESS_TOKEN.equals(tokenType);
        } catch (Exception e) {
            log.warn("JWT令牌类型验证失败: {}", e.getMessage());
            return false;
        }
    }


}