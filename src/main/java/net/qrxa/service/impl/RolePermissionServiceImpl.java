package net.qrxa.service.impl;

import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.RolePermissionMapper;
import net.qrxa.model.entity.RolePermission;
import net.qrxa.service.RolePermissionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RolePermissionServiceImpl extends BaseServiceImpl<RolePermissionMapper, RolePermission> implements RolePermissionService {
    
    @Override
    public boolean insertBatch(List<RolePermission> rolePermissions) {
        return saveBatch(rolePermissions);
    }
} 