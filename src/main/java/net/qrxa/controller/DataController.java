package net.qrxa.controller;

import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.common.utils.SystemInfoUtils;
import net.qrxa.framework.common.utils.RedisCache;
import net.qrxa.model.dto.SystemInfoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.RedisConnectionCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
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
    private final DataSource dataSource;
    private final RedisCache redisCache;
    private final RedisTemplate<Object, Object> redisTemplate;
    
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

    /**
     * 获取系统信息
     * 包括操作系统信息、CPU使用率、内存使用情况等
     */
    @Operation(summary = "获取系统信息")
    @GetMapping("/systemInfo")
    public Result<SystemInfoDTO> getSystemInfo() {
        return success(SystemInfoUtils.getSystemInfo());
    }

    /**
     * 系统健康检查
     * 检查系统关键组件状态
     */
    @Operation(summary = "系统健康检查")
    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> healthInfo = new HashMap<>();
        
        // 检查数据库连接
        boolean dbStatus = checkDatabaseConnection();
        healthInfo.put("database", dbStatus ? "UP" : "DOWN");
        
        // 检查Redis连接
        boolean redisStatus = checkRedisConnection();
        healthInfo.put("redis", redisStatus ? "UP" : "DOWN");
        
        // 系统内存信息
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory() / 1024 / 1024;
        long freeMemory = runtime.freeMemory() / 1024 / 1024;
        long maxMemory = runtime.maxMemory() / 1024 / 1024;
        
        Map<String, Object> memoryInfo = new HashMap<>();
        memoryInfo.put("total", totalMemory + "MB");
        memoryInfo.put("free", freeMemory + "MB");
        memoryInfo.put("max", maxMemory + "MB");
        memoryInfo.put("used", (totalMemory - freeMemory) + "MB");
        
        healthInfo.put("memory", memoryInfo);
        healthInfo.put("status", dbStatus && redisStatus ? "UP" : "DOWN");
        
        return success(healthInfo);
    }
    
    /**
     * 检查数据库连接
     */
    private boolean checkDatabaseConnection() {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(3);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 检查Redis连接
     */
    private boolean checkRedisConnection() {
        try {
            // 使用RedisTemplate执行ping命令检查连接
            return "PONG".equals(redisTemplate.execute(RedisConnectionCommands::ping));
        } catch (Exception e) {
            return false;
        }
    }
}
