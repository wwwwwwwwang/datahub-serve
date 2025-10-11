package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.Gender;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 用户数据传输对象
 * 用于用户信息的创建和更新
 * 包含数据验证规则
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "用户修改个人信息")
public class UpdateProfileRequest {

    @Schema(description = "用户ID")
    private Long id;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 50, message = "昵称长度不能超过{max}个字符")
    @Schema(description = "昵称", example = "系统管理员")
    private String nickname;

    /**
     * 性别
     */
    @NotNull(message = "性别不能为空")
    @Schema(description = "性别", example = "男：MALE，女：FEMALE")
    private Gender gender;
}