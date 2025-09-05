package net.qrxa.controller;

import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.model.entity.Permission;
import net.qrxa.model.vo.RouterVo;
import net.qrxa.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 * 提供权限相关的接口
 * 
 * @date 2024/01/01
 */
@Tag(name = "权限管理", description = "提供权限管理相关接口")
@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
public class PermissionController extends BaseController {

    private final PermissionService permissionService;

    @Operation(summary = "获取用户菜单路由")
    @GetMapping("/routes")
    public Result<List<RouterVo>> getRouters() {
        List<RouterVo> routerVoList = permissionService.getUserRouters();
        return success(routerVoList);
    }

    @Operation(summary = "获取权限树")
    @GetMapping("/tree")
    public Result<List<Permission>> getTree() {
        List<Permission> tree = permissionService.getPermissionTree();
        return success(tree);
    }

    @Operation(summary = "获取权限详情")
    @GetMapping("/info/{id}")
    public Result<Permission> getById(@PathVariable Long id) {
        Permission permission = permissionService.getById(id);
        return success(permission);
    }

    @Operation(summary = "新增权限")
    @PostMapping("/save")
    @Log(title = "新增权限")
    public Result<Boolean> save(@RequestBody Permission permission) {
        return success(permissionService.save(permission));
    }

    @Operation(summary = "修改权限")
    @PutMapping("/update")
    @Log(title = "修改权限")
    public Result<Boolean> update(@RequestBody Permission permission) {
        return success(permissionService.updateById(permission));
    }

    @Operation(summary = "删除权限")
    @DeleteMapping("/remove/{id}")
    @Log(title = "删除权限")
    public Result<Boolean> delete(@PathVariable Long id) {
        return success(permissionService.removeById(id));
    }
}
