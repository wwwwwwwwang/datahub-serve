package net.qrxa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.qrxa.model.entity.RolePermission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色权限关联数据访问接口
 * 基于MyBatis-Plus的BaseMapper实现
 * 提供角色权限关联表的基本CRUD操作
 * 
 * @date 2024/01/01
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermission> {
    // 使用MyBatis-Plus提供的基础方法即可
} 