package net.qrxa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.common.utils.TokenUtil;
import net.qrxa.framework.common.verification.VerificationServiceManager;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.enums.BusinessType;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.request.LoginRequest;
import net.qrxa.model.request.RefreshTokenRequest;
import net.qrxa.model.request.RegisterRequest;
import net.qrxa.model.request.ResetPasswordRequest;
import net.qrxa.model.response.AuthResponse;
import net.qrxa.service.UserService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 * 提供登录、注册等认证相关接口
 *
 * @date 2024/01/01
 */
@Tag(name = "认证管理", description = "提供登录、注册等认证相关接口")
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController extends BaseController {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final TokenUtil tokenUtil;
    private final VerificationServiceManager verificationServiceManager;

    /**
     * 用户登录
     * 验证用户名密码并生成JWT令牌
     *
     * @param loginRequest 登录请求参数
     * @param request HTTP请求对象
     * @return 登录结果，包含JWT令牌
     */
    @Log(title = "用户登录", businessType = BusinessType.OTHER)
    @Operation(summary = "用户登录", description = "验证用户名密码并生成JWT令牌")
    @PostMapping("/login")
    public Result<AuthResponse> login(
            @Parameter(description = "登录参数") @Validated @RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {
        // 验证验证码
        validateCaptcha(loginRequest.getCaptchaKey(), loginRequest.getCaptcha());

        try {
            // 进行身份认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );

            // 处理登录并创建token
            TokenUtil.AuthToken authToken = tokenUtil.processLogin(authentication.getName());

            // 更新最后登录IP
            userService.updateLastLoginIp(loginRequest.getUsername(), request.getRemoteAddr());

            // 记录登录日志
            log.info("用户[{}]登录成功，IP: {}", loginRequest.getUsername(), request.getRemoteAddr());

            // 创建响应对象
            AuthResponse response = new AuthResponse(
                authentication.getName(),
                authToken.getTokenType(),
                authToken.getAccessToken(),
                authToken.getRefreshToken(),
                authToken.getExpiresIn(),
                authToken.getRefreshExpiresIn()
            );
            return success(response);
        } catch (DisabledException e) {
            log.warn("用户[{}]已被禁用", loginRequest.getUsername());
            return failure(ErrorCode.USER_DISABLED);
        } catch (BadCredentialsException e) {
            log.warn("用户[{}]账号或者密码错误", loginRequest.getUsername());
            return failure(ErrorCode.USER_PASSWORD_ERROR);
        }
    }

    /**
     * 刷新令牌
     * 使用刷新令牌获取新的访问令牌
     *
     * @param refreshTokenRequest 刷新令牌请求
     * @return 刷新结果，包含新的JWT令牌
     */
    @Operation(summary = "刷新令牌", description = "使用刷新令牌获取新的访问令牌和刷新令牌")
    @PostMapping("/refresh")
    public Result<AuthResponse> refreshToken(
            @Parameter(description = "刷新令牌参数") @Validated @RequestBody RefreshTokenRequest refreshTokenRequest) {

        String refreshToken = refreshTokenRequest.getRefreshToken();

        // 验证刷新令牌
        if (!tokenUtil.validateRefreshToken(refreshToken)) {
            log.warn("刷新令牌无效或已过期");
            return failure(ErrorCode.INVALID_TOKEN);
        }

        try {
            // 获取新的访问令牌和刷新令牌
            TokenUtil.AuthToken authToken = tokenUtil.refreshTokens(refreshToken);
            if (authToken == null) {
                return failure(ErrorCode.INVALID_TOKEN);
            }

            // 获取用户名
            String username = tokenUtil.getUsernameFromToken(refreshToken);

            // 创建响应
            AuthResponse response = new AuthResponse(
                username,
                authToken.getTokenType(),
                authToken.getAccessToken(),
                authToken.getRefreshToken(),
                authToken.getExpiresIn(),
                authToken.getRefreshExpiresIn()
            );
            return success(response);
        } catch (Exception e) {
            log.error("刷新令牌失败: {}", e.getMessage());
            return failure(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 用户退出
     * 清除token并清空安全上下文
     *
     * @param request HTTP请求对象
     * @return 退出结果
     */
    @Log(title = "用户退出", businessType = BusinessType.OTHER)
    @Operation(summary = "用户退出", description = "用户退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        // 获取当前用户信息
        String username = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "unknown";

        // 使token失效，包括加入黑名单和从Redis中删除
        tokenUtil.invalidateToken(request, username);

        // 清除Spring Security上下文
        SecurityContextHolder.clearContext();

        // 记录退出日志
        log.info("用户[{}]退出登录，IP: {}", username, request.getRemoteAddr());

        return success("退出成功");
    }

    /**
     * 用户注册
     * 验证邮箱验证码并创建新用户
     *
     * @param registerRequest 用户信息
     * @return 注册结果
     */
    @Log(title = "用户注册", businessType = BusinessType.INSERT)
    @Operation(summary = "用户注册", description = "注册新用户")
    @PostMapping("/register")
    public Result<Void> register(
            @Parameter(description = "用户信息") @Validated @RequestBody RegisterRequest registerRequest) {
        // 验证验证码
        validateAndRemoveCode(registerRequest.getEmail(), registerRequest.getCode(), VerificationCodeType.EMAIL);

        // 注册新用户
        userService.register(registerRequest);

        log.info("用户[{}]注册成功，邮箱: {}", registerRequest.getUsername(), registerRequest.getEmail());
        return success("注册成功");
    }

    /**
     * 重置密码
     * 验证邮箱验证码并重置密码
     *
     * @param request 重置密码请求参数
     * @return 重置结果
     */
    @Log(title = "重置密码", businessType = BusinessType.UPDATE)
    @Operation(summary = "重置密码")
    @PostMapping("/resetPassword")
    public Result<Void> resetPassword(@Validated @RequestBody ResetPasswordRequest request) {
        // 验证验证码
        validateAndRemoveCode(request.getEmail(), request.getCode(), VerificationCodeType.EMAIL);

        // 重置密码
        userService.resetPassword(request.getEmail(), request.getNewPassword());

        log.info("用户邮箱[{}]密码重置成功", request.getEmail());
        return success("密码重置成功");
    }

    /**
     * 验证并删除邮箱验证码
     *
     * @param account 账号（邮箱或手机号）
     * @param code 验证码
     * @param type 验证码类型
     */
    private void validateAndRemoveCode(String account, String code, VerificationCodeType type) {
        boolean verified = verificationServiceManager.verifyCode(account, code, type);
        ServiceAssert.state(verified, ErrorCode.INVALID_CODE_OR_EXPIRED);
        verificationServiceManager.removeCode(account, type);
    }

    /**
     * 验证图形验证码
     *
     * @param captchaKey 验证码key
     * @param captcha 验证码内容
     */
    private void validateCaptcha(String captchaKey, String captcha) {
        boolean verified = verificationServiceManager.verifyCode(captchaKey, captcha, VerificationCodeType.CAPTCHA);
        ServiceAssert.state(verified, ErrorCode.INVALID_CODE_OR_EXPIRED);
        verificationServiceManager.removeCode(captchaKey, VerificationCodeType.CAPTCHA);
    }
}