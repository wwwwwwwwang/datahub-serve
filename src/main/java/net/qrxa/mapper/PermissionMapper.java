package net.qrxa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.qrxa.model.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 权限数据访问接口
 * 基于MyBatis-Plus的BaseMapper实现
 * 提供权限表的基本CRUD操作和自定义查询
 * 
 * @date 2024/01/01
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
    
    /**
     * 根据用户ID查询权限列表
     * 使用MyBatis-Plus的自定义SQL查询
     */
    @Select("SELECT DISTINCT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN sys_user_role ur ON rp.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} " +
            "AND p.deleted = 0 " +
            "ORDER BY p.order_num")
    List<Permission> selectByUserId(Long userId);

    /**
     * 根据角色ID查询权限列表
     * 使用MyBatis-Plus的自定义SQL查询
     */
    @Select("SELECT p.* FROM sys_permission p " +
            "INNER JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "WHERE rp.role_id = #{roleId} " +
            "AND p.deleted = 0 " +
            "ORDER BY p.order_num")
    List<Permission> selectByRoleId(Long roleId);
} 