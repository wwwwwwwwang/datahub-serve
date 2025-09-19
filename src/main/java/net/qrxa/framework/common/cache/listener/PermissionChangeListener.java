package net.qrxa.framework.common.cache.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.cache.event.PermissionChangeEvent;
import net.qrxa.framework.common.constants.SystemConstants;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 权限变更事件监听器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionChangeListener {
    
    private final CacheManager cacheManager;
    
    @EventListener
    public void handlePermissionChangeEvent(PermissionChangeEvent event) {
        log.info("收到权限变更事件: {}", event.getMessage());
        // 清除资源角色缓存
        Optional.ofNullable(cacheManager.getCache(SystemConstants.RESOURCE_ROLES_KEY))
                .ifPresent(Cache::clear);
    }
} 