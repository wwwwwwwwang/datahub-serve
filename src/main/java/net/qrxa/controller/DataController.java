package net.qrxa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.Optional;

/**
 * 数据统计控制器
 * 提供系统各模块数据统计功能
 *
 * @version 1.0
 */
@Tag(name = "数据统计", description = "提供系统各模块的数据统计接口")
@RestController
@RequestMapping("/data")
@RequiredArgsConstructor
public class DataController extends BaseController {
    private final CacheManager cacheManager;

    /**
     * 刷新权限缓存
     * @return
     */
    @Operation(summary = "刷新权限缓存")
    @GetMapping("/refresh")
    public Result<Boolean> refresh() {
        // 获取所有缓存名称
        Collection<String> cacheNames = cacheManager.getCacheNames();
        
        // 如果没有缓存,直接返回成功
        if (cacheNames == null || cacheNames.isEmpty()) {
            return success(true);
        }
        
        // 遍历所有缓存并清除
        cacheNames.forEach(cacheName -> 
            Optional.ofNullable(cacheManager.getCache(cacheName))
                .ifPresent(cache -> cache.clear())
        );
        
        // 返回清除成功
        return success(true);
    }
}
