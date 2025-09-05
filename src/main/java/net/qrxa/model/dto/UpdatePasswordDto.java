package net.qrxa.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 密码更新请求对象
 *
 * @date 2024/01/01
 */
@Data
public class UpdatePasswordDto {
    
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 原密码
     */
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    /**
     * 新密码
     */
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
} 