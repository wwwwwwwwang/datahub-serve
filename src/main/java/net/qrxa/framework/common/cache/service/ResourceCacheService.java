package net.qrxa.framework.common.cache.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.cache.event.PermissionChangeEvent;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.mapper.PermissionMapper;
import net.qrxa.mapper.RoleMapper;
import net.qrxa.model.entity.Permission;
import net.qrxa.model.entity.Role;
import net.qrxa.model.entity.RolePermission;
import net.qrxa.model.enums.PermissionType;
import net.qrxa.model.enums.Status;
import net.qrxa.service.RolePermissionService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 平台资源权限配置服务
 * 
 * 核心功能：
 * 1. 权限数据的加载和缓存管理
 * 2. 缓存版本控制和一致性维护
 * 3. 权限变更事件处理
 * 4. 性能监控和指标统计
 * 
 * 设计思路：
 * 1. 采用双重检查锁保证线程安全
 * 2. 使用版本号机制确保分布式缓存一致性
 * 3. 通过事件机制处理权限变更
 * 4. 实现完整的监控指标收集
 * 
 * @date 2024/01/01
 **/
@Slf4j
@Component
@EnableCaching
@RequiredArgsConstructor
public class ResourceCacheService implements InitializingBean, ApplicationEventPublisherAware {

    // 数据访问层依赖
    private final PermissionMapper permissionMapper;  // 权限数据访问接口
    private final RoleMapper roleMapper;  // 角色数据访问接口
    private final RolePermissionService rolePermissionService;  // 角色-权限关联服务
    private final CacheManager cacheManager;  // Spring缓存管理器
    private final ResourceVersion resourceVersion;
    private ApplicationEventPublisher applicationEventPublisher;  // Spring事件发布器

    // 监控指标定义
    private final AtomicLong cacheLoadCount = new AtomicLong(0);  // 缓存加载总次数计数器
    private final AtomicLong cacheLoadErrorCount = new AtomicLong(0);  // 加载失败次数计数器
    private final AtomicInteger currentCacheSize = new AtomicInteger(0);  // 当前缓存条目数
    private final Map<String, Long> loadTimeHistory = new ConcurrentHashMap<>();  // 最近10次加载时间记录

    /**
     * 本地缓存的版本号
     * volatile保证多线程下的可见性
     * 用于与Redis中的全局版本号进行比对
     */
    private volatile String localVersion;

    /**
     * 缓存加载计数器
     * 用于判断是否是首次加载
     */
    private int cacheCount = 0;

    /**
     * 获取资源角色映射
     * 
     * 实现思路：
     * 1. 检查本地版本号是否初始化
     * 2. 获取缓存数据
     * 3. 版本号比对，确保数据一致性
     * 4. 按需重新加载数据
     * 
     * 并发处理：
     * 1. 使用双重检查锁保证线程安全
     * 2. volatile保证版本号的可见性
     * 3. synchronized确保同一时刻只有一个线程加载数据
     * 
     * @return 资源角色映射关系
     */
    public Map<String, Set<String>> getResourceRoles() {
        // 首先检查本地版本号是否存在
        if (Objects.isNull(localVersion)) {
            synchronized (this) {
                if (Objects.isNull(localVersion)) {
                    localVersion = resourceVersion.getCurrentVersion();
                }
            }
        }

        // 获取缓存数据
        Cache cache = cacheManager.getCache(SystemConstants.RESOURCE_ROLES_KEY);
        Map<String, Set<String>> resourceRoles = Objects.nonNull(cache) ? 
            cache.get(SystemConstants.RESOURCE_ROLES_KEY, Map.class) : null;

        // 如果缓存为空或版本不一致，重新加载
        if (Objects.isNull(resourceRoles) || !resourceVersion.isLatestVersion(localVersion)) {
            synchronized (this) {
                // 双重检查
                resourceRoles = Objects.nonNull(cache) ? 
                    cache.get(SystemConstants.RESOURCE_ROLES_KEY, Map.class) : null;
                if (Objects.isNull(resourceRoles) || !resourceVersion.isLatestVersion(localVersion)) {
                    resourceRoles = loadResourceRoles();
                }
            }
        }

        return resourceRoles;
    }

    /**
     * 处理权限变更事件
     * 
     * 处理流程：
     * 1. 重新加载权限数据
     * 2. 更新全局版本号
     * 3. 更新本地版本号
     * 4. 记录错误计数（如果发生）
     * 
     * 异常处理：
     * 1. 捕获所有异常避免影响业务
     * 2. 记录详细错误日志
     * 3. 更新错误计数指标
     */
    @EventListener(PermissionChangeEvent.class)
    public void onPermissionChange(PermissionChangeEvent event) {
        log.info("检测到权限变更，更新权限缓存：{}", event.getMessage());
        try {
            loadResourceRoles();
        } catch (Exception e) {
            log.error("更新权限缓存失败: {}", e.getMessage(), e);
            cacheLoadErrorCount.incrementAndGet();
        }
    }

    /**
     * 加载资源角色映射关系
     * 该方法会从数据库加载所有启用的角色和按钮类型的权限
     * 构建资源路径到角色集合的映射关系，并更新到缓存中
     *
     * @return 资源路径到角色集合的映射关系
     */
    public Map<String, Set<String>> loadResourceRoles() {
        // 记录加载开始时间和生成唯一加载ID
        long startTime = System.currentTimeMillis();
        String loadId = UUID.randomUUID().toString();
        
        try {
            // 增加加载计数并记录开始日志
            cacheLoadCount.incrementAndGet();
            log.info("开始加载权限缓存 [{}]", loadId);
            
            Map<String, Set<String>> resourceRolesMap = new HashMap<>();

            // 1. 加载启用状态的角色
            List<Role> roles = roleMapper.selectList(
                    Wrappers.lambdaQuery(Role.class)
                            .eq(Role::getStatus, Status.ENABLED)
            );
            ServiceAssert.notEmpty(roles, ErrorCode.ROLE_NOT_FOUND.getDesc());

            // 2. 加载按钮类型的权限
            List<Permission> permissions = permissionMapper.selectList(
                    Wrappers.lambdaQuery(Permission.class)
                            .eq(Permission::getType, PermissionType.BUTTON)
            );
            ServiceAssert.notEmpty(permissions, ErrorCode.PERMISSION_NOT_FOUND.getDesc());

            // 3. 构建权限映射关系
            buildResourceRolesMap(roles, permissions, resourceRolesMap);

            // 4. 更新缓存和版本号
            updateCache(resourceRolesMap);

            // 5. 更新监控指标
            updateMetrics(startTime, resourceRolesMap.size(), loadId);

            return resourceRolesMap;
        } catch (Exception e) {
            // 记录错误并更新错误计数
            cacheLoadErrorCount.incrementAndGet();
            log.error("加载资源权限失败 [{}]: {}", loadId, e.getMessage(), e);
            throw new RuntimeException("加载资源权限失败", e);
        }
    }

    /**
     * 构建资源角色映射关系
     * 根据角色和权限信息，构建资源路径到角色的映射关系
     *
     * @param roles 角色列表
     * @param permissions 权限列表
     * @param resourceRolesMap 资源角色映射结果集
     */
    private void buildResourceRolesMap(List<Role> roles, List<Permission> permissions, 
            Map<String, Set<String>> resourceRolesMap) {
        // 提取角色ID和权限ID集合
        Set<Long> roleIds = roles.stream().map(Role::getId).collect(Collectors.toSet());
        Set<Long> permissionIds = permissions.stream().map(Permission::getId).collect(Collectors.toSet());
        
        // 查询角色-权限关联关系
        List<RolePermission> rolePermissions = rolePermissionService.list(
                Wrappers.lambdaQuery(RolePermission.class)
                        .in(RolePermission::getRoleId, roleIds)
                        .in(RolePermission::getPermissionId, permissionIds)
        );

        // 按角色ID分组
        Map<Long, List<RolePermission>> rolePermissionMap = rolePermissions.stream()
                .collect(Collectors.groupingBy(RolePermission::getRoleId));

        // 处理每个角色的权限
        roles.forEach(r -> processRolePermissions(r, permissions, rolePermissionMap, resourceRolesMap));
    }

    /**
     * 处理角色权限
     * 处理单个角色的所有权限，建立资源路径到角色的映射
     *
     * @param role 角色信息
     * @param permissions 所有权限列表
     * @param rolePermissionMap 角色-权限关联关系映射
     * @param resourceRolesMap 资源角色映射结果集
     */
    private void processRolePermissions(Role role, List<Permission> permissions,
            Map<Long, List<RolePermission>> rolePermissionMap, 
            Map<String, Set<String>> resourceRolesMap) {
        // 获取当前角色的所有权限
        List<RolePermission> rps = rolePermissionMap.get(role.getId());
        // 如果当前角色有权限，则遍历每个权限处理
        if (CollUtil.isNotEmpty(rps)) {
            for (RolePermission rp : rps) {
                // 根据权限ID查找权限对象，并处理权限对应的资源路径
                permissions.stream()
                        .filter(p -> Objects.equals(p.getId(), rp.getPermissionId()))
                        .findFirst()
                        .ifPresent(p -> processPermissionPaths(p, role.getCode(), resourceRolesMap));
            }
        }
    }

    /**
     * 处理权限路径
     * 处理单个权限的路径，支持多路径配置（以逗号分隔）
     *
     * @param permission 权限信息
     * @param roleCode 角色编码
     * @param resourceRolesMap 资源角色映射结果集
     */
    private void processPermissionPaths(Permission permission, String roleCode,
            Map<String, Set<String>> resourceRolesMap) {
        // 检查权限路径是否不为空
        if (StrUtil.isNotBlank(permission.getPath())) {
            // 判断权限路径是否包含逗号，以确定是否为多路径配置
            if (permission.getPath().contains(SystemConstants.SEPARATOR_COMMA)) {
                // 处理多路径配置
                Arrays.stream(permission.getPath().split(SystemConstants.SEPARATOR_COMMA))
                        .forEach(path -> addResourceRole(resourceRolesMap, path, roleCode));
            } else {
                // 处理单路径配置
                addResourceRole(resourceRolesMap, permission.getPath(), roleCode);
            }
        }
    }

    /**
     * 更新缓存和版本号
     * 统一处理缓存更新和版本号变更
     *
     * @param resourceRoles 资源角色映射
     */
    private void updateCache(Map<String, Set<String>> resourceRoles) {
        Cache cache = cacheManager.getCache(SystemConstants.RESOURCE_ROLES_KEY);
        if (Objects.nonNull(cache)) {
            cache.clear();
            cache.put(SystemConstants.RESOURCE_ROLES_KEY, resourceRoles);
            localVersion = resourceVersion.updateVersion();
        }
    }

    /**
     * 更新监控指标
     * 记录本次加载的性能指标，并维护历史记录
     *
     * @param startTime 加载开始时间
     * @param newSize 新缓存的条目数
     * @param loadId 本次加载的唯一标识
     */
    private void updateMetrics(long startTime, int newSize, String loadId) {
        long endTime = System.currentTimeMillis();
        long loadTime = endTime - startTime;
        
        // 更新加载时间历史记录
        loadTimeHistory.put(loadId, loadTime);
        // 只保留最近10次的记录
        if (loadTimeHistory.size() > 10) {
            String oldestKey = loadTimeHistory.keySet().iterator().next();
            loadTimeHistory.remove(oldestKey);
        }
        
        // 更新缓存大小指标
        currentCacheSize.set(newSize);
        
        // 计算平均加载时间
        double avgLoadTime = loadTimeHistory.values().stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0.0);
        
        // 输出监控日志
        log.info("权限缓存加载完成 [{}] - 耗时: {}ms, 缓存条数: {}, 平均加载时间: {}ms", 
                loadId, loadTime, newSize, String.format("%.2f", avgLoadTime));
    }

    /**
     * 获取监控指标
     * 返回当前缓存的所有监控指标
     *
     * @return 监控指标Map，包含总加载次数、错误次数、缓存大小、平均加载时间等
     */
    public Map<String, Object> getMetrics() {
        // 创建一个HashMap来存储监控指标
        Map<String, Object> metrics = new HashMap<>();
        // 将总加载次数放入监控指标中
        metrics.put("totalLoadCount", cacheLoadCount.get());
        // 将错误次数放入监控指标中
        metrics.put("errorCount", cacheLoadErrorCount.get());
        // 将当前缓存大小放入监控指标中
        metrics.put("currentCacheSize", currentCacheSize.get());
        // 将平均加载时间放入监控指标中
        metrics.put("averageLoadTime", calculateAverageLoadTime());
        // 将最后一次加载时间放入监控指标中
        metrics.put("lastLoadTime", getLastLoadTime());
        // 返回监控指标Map
        return metrics;
    }

    /**
     * 计算平均加载时间
     * 计算最近几次加载的平均耗时
     *
     * @return 平均加载时间（毫秒）
     */
    private double calculateAverageLoadTime() {
        // 如果没有历史加载时间记录，则返回0.0
        if (loadTimeHistory.isEmpty()) {
            return 0.0;
        }
        // 使用流处理loadTimeHistory的值，转换为Long型流，计算平均值，如果没有值则返回0.0
        return loadTimeHistory.values().stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0.0);
    }

    /**
     * 获取最后一次加载时间
     * 获取最近一次缓存加载的耗时
     *
     * @return 最后一次加载时间（毫秒）
     */
    private long getLastLoadTime() {
        // 如果没有加载历史记录，则返回0表示没有记录
        if (loadTimeHistory.isEmpty()) {
            return 0L;
        }
        // 使用Stream API获取最后一个加载时间记录，如果不存在则默认返回0
        // 这里通过reduce方法将所有值按照从后向前的顺序进行合并，最终得到最后一个加载时间
        return loadTimeHistory.values().stream()
                .reduce((first, second) -> second)
                .orElse(0L);
    }

    /**
     * 重置监控指标
     * 清空所有监控计数器和历史记录
     */
    public void resetMetrics() {
        // 重置缓存加载计数为0
        cacheLoadCount.set(0);
        // 重置缓存加载错误计数为0
        cacheLoadErrorCount.set(0);
        // 重置当前缓存大小为0
        currentCacheSize.set(0);
        // 清空加载时间历史记录
        loadTimeHistory.clear();
        // 记录重置操作的日志信息
        log.info("监控指标已重置");
    }

    /**
     * 添加资源角色映射
     * 将角色添加到指定资源路径的角色集合中
     *
     * @param resourceRolesMap 资源角色映射
     * @param resource 资源路径
     * @param role 角色编码
     */
    private void addResourceRole(Map<String, Set<String>> resourceRolesMap,
                                 String resource, String role) {
        Set<String> roles = resourceRolesMap.computeIfAbsent(resource, k -> new HashSet<>());
        roles.add(role);
        log.debug("添加资源权限映射: {} -> {}", resource, role);
    }

    /**
     * Spring容器初始化后的回调方法
     * 
     * 初始化流程：
     * 1. 加载初始权限数据
     * 2. 初始化本地版本号
     * 3. 准备监控指标
     * 
     * 执行时机：
     * - 在Spring容器完成bean装配后
     * - 在应用程序开始处理请求前
     *
     * @return 无
     */
    @Override
    public void afterPropertiesSet() {
        // 使用异步方式加载权限缓存
        CompletableFuture.runAsync(() -> {
            try {
                log.info("异步加载权限缓存开始");
                loadResourceRoles();
                log.info("异步加载权限缓存完成");
            } catch (Exception e) {
                log.error("异步加载权限缓存失败", e);
            }
        });
    }


    /**
     * 设置Spring事件发布器
     * 实现ApplicationEventPublisherAware接口的回调方法
     *
     * @param applicationEventPublisher Spring事件发布器
     */
    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    /**
     * 执行全量缓存加载
     * 加载资源、角色、权限的缓存信息
     * 首次加载不触发权限变更事件，后续加载触发事件通知
     */
    public void doCacheAll() {
        log.info("开始加载资源、角色、权限缓存, CacheManager: {}", this.cacheManager);
        try {
            // 加载资源角色
            this.loadResourceRoles();
            // 更新计数
            cacheCount++;
            // 非首次加载时发布事件
            if (cacheCount > 1) {
                this.applicationEventPublisher.publishEvent(new PermissionChangeEvent(this, "PermissionChangeEvent"));
            }
            log.info("缓存加载完成");
        } catch (Exception e) {
            log.error("缓存加载失败: {}", e.getMessage(), e);
            cacheLoadErrorCount.incrementAndGet();
            throw e;
        }
    }
}
