package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_email_limit")
public class EmailLimit extends BaseEntity {
    
    /**
     * 每日最大发送次数
     */
    private Integer maxPerDay;
    
    /**
     * 每小时最大发送次数
     */
    private Integer maxPerHour;
    
    /**
     * 最小发送间隔(秒)
     */
    private Integer minInterval;
    
    /**
     * 是否启用自动封禁
     */
    private Boolean enableAutoBlock;
    
    /**
     * 自动封禁失败阈值
     */
    private Integer failureThreshold;
} 