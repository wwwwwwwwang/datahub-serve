package net.qrxa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.qrxa.model.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联数据访问接口
 * 基于MyBatis-Plus的BaseMapper实现
 * 提供用户角色关联表的基本CRUD操作
 * 
 * @date 2024/01/01
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
    // 使用MyBatis-Plus提供的基础方法即可
} 