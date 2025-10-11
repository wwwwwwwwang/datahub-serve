package net.qrxa.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import net.qrxa.framework.common.cache.service.ResourceCacheService;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.PermissionMapper;
import net.qrxa.model.entity.Permission;
import net.qrxa.model.enums.PermissionType;
import net.qrxa.model.vo.RouterVo;
import net.qrxa.service.PermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 * 提供权限管理相关的业务逻辑实现
 * 
 * @date 2024/01/01
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl extends BaseServiceImpl<PermissionMapper, Permission> implements PermissionService {

    private final ResourceCacheService resourceCacheService;

    /**
     * 获取权限树
     * 返回所有权限数据，并以树形结构展示
     *
     * @return 权限树列表
     */
    @Override
    public List<Permission> getPermissionTree() {
        List<Permission> permissions = list(
                Wrappers.<Permission>lambdaQuery()
                        .orderByAsc(Permission::getOrderNum)
        );
        return buildTree(permissions);
    }

    /**
     * 根据用户ID获取权限列表
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    @Override
    public List<Permission> getPermissionsByUserId(Long userId) {
        ServiceAssert.notNull(userId, "用户ID不能为空");
        return baseMapper.selectByUserId(userId);
    }

    /**
     * 根据角色ID获取权限列表
     *
     * @param roleId 角色ID
     * @return 权限列表
     */
    @Override
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        ServiceAssert.notNull(roleId, "角色ID不能为空");
        return baseMapper.selectByRoleId(roleId);
    }

    /**
     * 检查权限编码是否已存在（排除指定ID）
     *
     * @param code 权限编码
     * @param excludeId 排除的权限ID
     * @return 若存在返回true，否则返回false
     */
    @Override
    public boolean checkCodeExists(String code, Long excludeId) {
        ServiceAssert.notEmpty(code, "权限编码不能为空");
        return count(
                Wrappers.<Permission>lambdaQuery()
                        .eq(Permission::getCode, code)
                        .ne(Objects.nonNull(excludeId), Permission::getId, excludeId)
        ) > 0;
    }

    /**
     * 保存权限信息
     *
     * @param permission 权限对象
     * @return 保存结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(Permission permission) {
        ServiceAssert.notNull(permission, "权限信息不能为空");
        ServiceAssert.notEmpty(permission.getCode(), "权限编码不能为空");
        ServiceAssert.notEmpty(permission.getName(), "权限名称不能为空");

        // 检查权限编码是否存在
        ServiceAssert.isNull(
            lambdaQuery().eq(Permission::getCode, permission.getCode()).one(),
            "权限编码已存在"
        );

        // 检查父权限是否存在
        if (!permission.getParentId().equals(0L)) {
            ServiceAssert.notNull(
                getById(permission.getParentId()),
                "父权限不存在"
            );
        }

        boolean result = super.save(permission);
        if (result) {
            // 更新缓存
            resourceCacheService.doCacheAll();
        }
        return result;
    }

    /**
     * 根据ID更 新权限信息
     *
     * @param permission 权限对象
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Permission permission) {
        ServiceAssert.notNull(permission, "权限信息不能为空");
        ServiceAssert.notNull(permission.getId(), "权限ID不能为空");
        ServiceAssert.notEmpty(permission.getCode(), "权限编码不能为空");
        ServiceAssert.notEmpty(permission.getName(), "权限名称不能为空");

        Permission existPermission = getById(permission.getId());
        ServiceAssert.notNull(existPermission,"权限不存在");

        // 检查权限编码是否存在（排除自身）
        if (!Objects.equals(existPermission.getCode(), permission.getCode())) {
            ServiceAssert.isNull(
                lambdaQuery()
                    .eq(Permission::getCode, permission.getCode())
                    .ne(Permission::getId, permission.getId())
                    .one(),
                "权限编码已存在"
            );
        }

        // 检查父权限是否存在
        if (!permission.getParentId().equals(0L)) {
            ServiceAssert.notNull(
                getById(permission.getParentId()),
                "父权限不存在"
            );
        }

        boolean result = super.updateById(permission);
        if (result) {
            // 更新缓存
            resourceCacheService.doCacheAll();
        }
        return result;
    }

    /**
     * 根据ID删除权限
     *
     * @param id 权限ID
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(Serializable id) {
        ServiceAssert.notNull(id, "权限ID不能为空");

        // 检查是否有子权限
        ServiceAssert.state(
            !lambdaQuery().eq(Permission::getParentId, id).exists(),
                ErrorCode.OPERATION_FAILURE.code(),
            "请先删除子权限"
        );

        boolean result = super.removeById(id);
        if (result) {
            // 更新缓存
            resourceCacheService.doCacheAll();
        }
        return result;
    }

    /**
     * 构建权限树
     * 将权限列表转换为树形结构
     *
     * @param permissions 权限列表
     * @return 权限树列表
     */
    private List<Permission> buildTree(List<Permission> permissions) {
        Map<Long, List<Permission>> childrenMap = permissions.stream()
                .filter(p -> !p.getParentId().equals(0L))
                .collect(Collectors.groupingBy(Permission::getParentId));

        permissions.forEach(p -> p.setChildren(childrenMap.getOrDefault(p.getId(), new ArrayList<>())));

        return permissions.stream()
                .filter(p -> p.getParentId().equals(0L))
                .collect(Collectors.toList());
    }

    @Override
    public List<RouterVo> getUserRouters() {
        // 获取当前用户的权限列表
        List<Permission> permissions = getPermissionsByUserId(SecurityUtils.getCurrentUserId());

        // 过滤出菜单类型的权限（目录和菜单，不包括按钮）
        List<Permission> menuPermissions = permissions.stream()
                .filter(p -> PermissionType.BUTTON != p.getType())
                .sorted(Comparator.comparing(Permission::getOrderNum))
                .collect(Collectors.toList());

        // 构建路由树，从顶级菜单(parentId=0)开始，初始状态下没有Layout父级
        return buildRouterTree(menuPermissions, permissions, 0L, false);
    }

    /**
     * 构建路由树
     *
     * @param menuPermissions 菜单权限列表
     * @param allPermissions 所有权限列表
     * @param parentId 父级ID
     * @param hasLayoutParent 当前路由的父级是否已经是Layout组件
     * @return 路由列表
     */
    private List<RouterVo> buildRouterTree(
            List<Permission> menuPermissions,
            List<Permission> allPermissions,
            Long parentId,
            boolean hasLayoutParent) {

        List<RouterVo> routers = new ArrayList<>();

        menuPermissions.stream()
                .filter(permission -> permission.getParentId().equals(parentId))
                .forEach(permission -> {
                    RouterVo router = new RouterVo();
                    router.setName(permission.getName());

                    // 处理路由路径
                    String path = permission.getPath();
                    if (parentId == 0L) {
                        // 一级路由保持原样
                        router.setPath(path);
                    } else {
                        // 子路由去掉父级路径
                        router.setPath(path.substring(path.lastIndexOf("/") + 1));
                    }

                    // 处理组件路径
                    String component = permission.getComponent();

                    // 关键修改: 检测是否存在嵌套Layout的情况
                    boolean isCurrentLayout = "Layout".equals(component);

                    // 如果父级已经是Layout，并且当前也是Layout，则使用替代组件
                    if (hasLayoutParent && isCurrentLayout) {
                        // 使用替代组件，如Container
                        router.setComponent("Container");
                    } else {
                        // 正常处理组件
                        if (isCurrentLayout) {
                            router.setComponent(component);
                        } else {
                            // 移除开头的 views/ 和结尾的 .vue
                            component = component.replaceFirst("^views/", "")
                                    .replaceFirst("\\.vue$", "");
                            router.setComponent(component);
                        }
                    }

                    router.setRedirect(permission.getType() == PermissionType.DIRECTORY ? "noRedirect" : null);
                    router.setHidden(Objects.nonNull(permission.getHidden()) && permission.getHidden());

                    // 获取当前菜单及其子菜单下的所有按钮权限
                    Set<String> perms = getPermissionCodes(permission.getId(), allPermissions);

                    // 设置meta信息
                    RouterVo.MetaVo meta = new RouterVo.MetaVo(
                            permission.getName(),
                            permission.getIcon(),
                            Objects.nonNull(permission.getKeepAlive()) && permission.getKeepAlive(),
                            perms
                    );
                    router.setMeta(meta);

                    // 递归构建子路由，使用当前权限的ID作为父ID
                    // 传递当前组件是否为Layout的信息给子级
                    List<RouterVo> children = buildRouterTree(
                            menuPermissions,
                            allPermissions,
                            permission.getId(),
                            isCurrentLayout || hasLayoutParent
                    );

                    if (!children.isEmpty()) {
                        router.setChildren(children);
                    }

                    routers.add(router);
                });

        return routers;
    }

    /**
     * 获取指定菜单及其子菜单下的有按钮权限标识
     */
    private Set<String> getPermissionCodes(Long menuId, List<Permission> permissions) {
        return permissions.stream()
                .filter(p->Objects.nonNull(p.getParentId()))
                .filter(p -> {
                    // 获取当前菜单的直接按钮权限
                    if (Objects.equals(p.getParentId(), menuId) && PermissionType.BUTTON.equals(p.getType())) {
                        return true;
                    }
                    // 获取子菜单的按钮权限
                    return permissions.stream()
                            .filter(menu -> Objects.nonNull(menu.getParentId()))
                            .anyMatch(menu -> Objects.equals(menu.getParentId(), menuId)
                                    && Objects.equals(p.getParentId(), menu.getId())
                                    && PermissionType.BUTTON.equals(p.getType()));
                })
                .map(Permission::getCode)
                .collect(Collectors.toSet());
    }
}
