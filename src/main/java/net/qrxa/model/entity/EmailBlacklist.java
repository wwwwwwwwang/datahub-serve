package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;

import java.util.Date;

/**
 * 黑名单实体类
 *
 * @author qrxa
 * @date 2023/08/07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_email_blacklist")
public class EmailBlacklist extends BaseEntity {
    
    /**
     * 黑名单类型(EMAIL/DOMAIN/IP)
     */
    private String type;
    
    /**
     * 黑名单值
     */
    private String value;
    
    /**
     * 加入黑名单原因
     */
    private String reason;
    
    /**
     * 封禁时间
     */
    private Date blockTime;
    
    /**
     * 过期时间
     */
    private Date expireTime;
} 