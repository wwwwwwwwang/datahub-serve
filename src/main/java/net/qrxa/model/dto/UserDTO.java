package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.entity.Role;
import net.qrxa.model.enums.Gender;
import net.qrxa.model.enums.Status;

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
@Schema(description = "用户信息传输对象")
public class UserDTO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "密码", example = "123456")
    private String password;

    @Schema(description = "昵称", example = "系统管理员")
    private String nickname;

    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;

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