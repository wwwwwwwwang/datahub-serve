package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_email_record")
public class EmailRecord extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 收件人邮箱
     */
    private String email;
    
    /**
     * 邮件主题
     */
    private String subject;
    
    /**
     * 邮件内容
     */
    private String content;
    
    /**
     * 发送状态(0:失败,1:成功)
     */
    private Boolean status;
    
    /**
     * 错误信息
     */
    private String errorMsg;
    
    /**
     * 发送者IP
     */
    private String ip;
} 