package net.qrxa.controller;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.dto.UpdateEmailDTO;
import net.qrxa.model.dto.UpdatePasswordDto;
import net.qrxa.model.dto.UserDTO;
import net.qrxa.model.entity.User;
import net.qrxa.model.enums.VerificationCodeType;
import net.qrxa.model.enums.Status;
import net.qrxa.framework.common.security.entity.LoginUser;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import net.qrxa.service.UserService;
import net.qrxa.framework.common.verification.VerificationServiceManager;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 * 提供用户相关的接口
 * 包括用户管理、角色分配等功能
 * 
 * @date 2024/01/01
 */
@Tag(name = "用户管理", description = "提供用户管理相关接口")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController extends BaseController {

    private final UserService userService;
    private final VerificationServiceManager verificationServiceManager;

    /** 用户列表，根据用户名查询 */
    @Operation(summary = "用户列表", description = "根据用户名查询用户列表")
    @GetMapping("/list")
    public Result<List<User>> list(
            @Parameter(description = "用户名") @RequestParam(required = false) String nickname) {
        return success(userService.listByNickname(nickname));
    }

    /**
     * 设置用户头像
     * @param userDTO 用户信息
     * @return 操作结果
     */
    @Operation(summary = "设置用户头像")
    @PostMapping("/profile/avatar")
    public Result<Void> uploadAvatar(@RequestBody UserDTO userDTO) {
        userService.uploadAvatar(userDTO.getAvatar(), SecurityUtils.getCurrentUserId());
        return success("头像设置成功");
    }

    /**
     * 修改用户密码
     * @param updatePasswordDto
     * @return 是否成功
     */
    @Operation(summary = "修改用户密码")
    @PutMapping("/profile/password")
    @Log(title = "修改用户密码")
    public Result<Boolean> updatePassword(
            @Parameter(description = "修改密码参数") @Validated @RequestBody UpdatePasswordDto updatePasswordDto) {
        // 用户id为当前用户id
        updatePasswordDto.setUserId(SecurityUtils.getCurrentUserId());
        return success("密码修改成功",userService.updatePassword(updatePasswordDto));
    }

    /**
     * 修改用户个人信息
     * @return
     */
    @Operation(summary = "用户修改个人信息")
    @PutMapping("/profile")
    @Log(title = "用户修改个人信息")
    public Result<Boolean> updateProfile(
            @Parameter(description = "用户个人信息") @RequestBody UserDTO userDTO) {
        userDTO.setId(SecurityUtils.getCurrentUserId());
        userService.updateUser(userDTO);
        return success();
    }

    /**
     * 获取用户个人信息
     * @return
     */
    @Operation(summary = "获取用户个人信息")
    @GetMapping("/profile")
    public Result<UserDTO> getProfile() {
        return success(userService.getUserById(SecurityUtils.getCurrentUserId()));
    }

    @Operation(summary = "分页查询用户", description = "支持多条件查询，需要管理员权限")
    @GetMapping("/page")
    public Result<Page<User>> page(
            @Parameter(description = "分页参数") Page<User> page,
            @Parameter(description = "查询条件") User user) {
        return success(userService.pageUsers(page, user));
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/current")
    public Result<LoginUser> getCurrentUser() {
        LoginUser currentUser = SecurityUtils.getCurrentUser();
        currentUser.setPassword(null);
        return success(currentUser);
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/info/{id}")
    public Result<UserDTO> getById(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        return success(userService.getUserById(id));
    }

    @Operation(summary = "添加用户")
    @PostMapping("/save")
    @Log(title = "添加用户")
    public Result<Boolean> save(
            @Parameter(description = "用户信息") @Validated @RequestBody UserDTO userDTO) {
        userService.saveUser(userDTO);
        return success();
    }

    @Operation(summary = "修改用户")
    @PutMapping("/update")
    @Log(title = "修改用户")
    public Result<Boolean> update(
            @Parameter(description = "用户信息") @Validated @RequestBody User user) {
        userService.updateById(user);
        return success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/remove/{id}")
    @Log(title = "删除用户")
    public Result<Boolean> delete(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        return success(userService.deleteUser(id));
    }

    /**
     * 修改用户状态
     * 需要管理员权限
     */
    @Operation(summary = "修改用户状态", description = "启用或禁用用户账号，需要管理员权限")
    @PutMapping("/status/{id}/{status}")
    @Log(title = "修改用户状态")
    public Result<Boolean> updateStatus(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(
                description = "状态", 
                schema = @Schema(implementation = Status.class)
            ) 
            @PathVariable Status status) {
        return success(String.format("用户%s成功", status.getDesc()),userService.updateStatus(id, status));
    }

    @Operation(summary = "重置密码")
    @PutMapping("/resetPassword/{id}")
    @Log(title = "重置密码")
    public Result<Void> resetPassword(
            @Parameter(description = "重置密码参数")
            @PathVariable Long id) {
        String password = RandomUtil.randomString(8);
        userService.resetPassword(id, password);
        return success("重置成功，新密码："+ password);
    }

    @Operation(summary = "分配角色")
    @PostMapping("/assignRoles/{id}")
    @Log(title = "分配角色")
    public Result<Void> assignRoles(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "角色ID列表") @RequestBody List<Long> roleIds) {
        boolean result = userService.assignRoles(id, roleIds);
        if (result){
            return success("角色分配成功");
        }else {
            return failure("角色分配失败");
        }
    }

    /**
     * 更换邮箱
     * @param updateEmailDTO 更换邮箱参数
     * @return 是否成功
     */
    @Operation(summary = "更换邮箱")
    @PutMapping("/profile/email")
    @Log(title = "更换邮箱")
    public Result<Boolean> updateEmail(
            @Parameter(description = "更换邮箱参数") @Validated @RequestBody UpdateEmailDTO updateEmailDTO) {
        // 验证验证码
        boolean verified = verificationServiceManager.verifyCode(
            updateEmailDTO.getNewEmail(), 
            updateEmailDTO.getCode(), 
            VerificationCodeType.EMAIL
        );
        ServiceAssert.isTrue(verified, "验证码错误或已过期");
        
        // 设置当前用户ID
        updateEmailDTO.setUserId(SecurityUtils.getCurrentUserId());
        
        // 更新邮箱
        boolean result = userService.updateEmail(updateEmailDTO);
        
        // 删除验证码
        verificationServiceManager.removeCode(updateEmailDTO.getNewEmail(), VerificationCodeType.EMAIL);
        
        return success("邮箱更新成功", result);
    }
} 