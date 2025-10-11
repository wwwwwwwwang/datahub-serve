package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 用户数据传输对象
 * 用于用户信息的创建和更新
 * 包含数据验证规则
 *
 * @date 2024/01/01
 */
@Data
@Schema(description = "设置用户头像")
public class UploadAvatarRequest {

    @Schema(description = "头像")
    @NotBlank(message = "头像不能为空")
    @Size(max = 255, message = "头像长度不能超过{max}")
    private String avatar;
}