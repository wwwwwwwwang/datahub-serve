package net.qrxa.model.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 自动封禁配置响应对象
 *
 * @author qrxa
 * @date 2024/01/01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "自动封禁配置响应")
public class AutoBlockConfigResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "是否启用自动封禁")
    private Boolean enableAutoBlock;
    
    @Schema(description = "失败阈值，24小时内失败次数超过此值将被自动封禁")
    private Integer failureThreshold;
} 