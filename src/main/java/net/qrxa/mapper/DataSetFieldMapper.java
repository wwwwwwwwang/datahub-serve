package net.qrxa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.qrxa.model.entity.DataSetField;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据集字段数据访问接口
 * 基于MyBatis-Plus BaseMapper实现
 * 提供数据集字段表的基础CRUD操作和自定义查询
 *
 * @author qrxa
 */
@Mapper
public interface DataSetFieldMapper extends BaseMapper<DataSetField> {

}
