package net.qrxa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.qrxa.model.entity.Model;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问接口
 * 基于MyBatis-Plus的BaseMapper实现
 * 提供检测模型信息表的基本CRUD操作和自定义查询
 *
 * @date 2024/01/01
 */
@Mapper
public interface ModelMapper extends BaseMapper<Model> {

}