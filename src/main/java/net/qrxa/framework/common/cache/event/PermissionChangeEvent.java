package net.qrxa.framework.common.cache.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 权限变更事件
 */
@Getter
public class PermissionChangeEvent extends ApplicationEvent {
    
    private final String message;
    
    public PermissionChangeEvent(Object source, String message) {
        super(source);
        this.message = message;
    }
} 