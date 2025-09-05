package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.BlacklistOperationEnum;
import net.qrxa.model.enums.BlacklistTypeEnum;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
@Schema(description = "黑名单操作请求")
public class BlacklistOperationRequest {
    
    @Schema(description = "操作类型: ADD(添加), REMOVE(移除)")
    @NotNull(message = "操作类型不能为空")
    private BlacklistOperationEnum operation;
    
    @Schema(description = "黑名单类型: EMAIL(邮箱), DOMAIN(域名), IP(IP地址)")
    @NotNull(message = "黑名单类型不能为空")
    private BlacklistTypeEnum type;
    
    @Schema(description = "要操作的值")
    private String value;
    
    @Schema(description = "要操作的值列表")
    private List<String> values;
    
    @Schema(description = "添加到黑名单的原因(仅添加操作时需要)")
    private String reason;
    
    @Schema(description = "过期时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireTime;
} 