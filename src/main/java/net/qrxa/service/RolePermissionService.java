package net.qrxa.service;

import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.RolePermission;

import java.util.List;

public interface RolePermissionService extends BaseService<RolePermission> {
    boolean insertBatch(List<RolePermission> rolePermissions);
} 