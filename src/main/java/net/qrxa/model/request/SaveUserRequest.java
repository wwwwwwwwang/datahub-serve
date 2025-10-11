package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.entity.Role;
import net.qrxa.model.enums.Gender;
import net.qrxa.model.enums.Status;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 用户数据传输对象
 * 用于用户信息的创建和更新
 * 包含数据验证规则
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "添加用户")
public class SaveUserRequest {

    @Schema(description = "用户ID")
    private Long id;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度必须在{min}-{max}个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "用户名只能包含字母、数字、下划线和连字符")
    @Schema(description = "用户名", example = "admin")
    private String username;

    @Size(min = 6, max = 20, message = "密码长度必须在{min}-{max}个字符之间")
    @Schema(description = "密码", example = "123456")
    private String password;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 50, message = "昵称长度不能超过{max}个字符")
    @Schema(description = "昵称", example = "系统管理员")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    /**
     * 性别
     */
    @Schema(description = "性别", example = "男：MALE，女：FEMALE")
    private Gender gender;

    @Schema(description = "状态：0-禁用，1-启用", example = "1")
    private Status status;

    @Schema(description = "是否为管理员：0-否，1-是", example = "1")
    private Boolean isAdmin;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Date createTime;

    /**
     * 最后登录地址
     */
    @Schema(description = "最后登录地址")
    private String lastLoginIp;

    /**
     * 最后登录城市
     */
    @Schema(description = "最后登录城市")
    private String lastLoginRegion;


    @Schema(description = "角色ID列表")
    private List<Role> roles;
} 