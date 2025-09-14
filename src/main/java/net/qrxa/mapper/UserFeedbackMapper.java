package net.qrxa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.qrxa.model.entity.UserFeedback;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户反馈数据访问接口
 * 基于MyBatis-Plus的BaseMapper实现
 * 提供用户反馈表的基本CRUD操作和自定义查询
 *
 * @date 2024/01/01
 */
@Mapper
public interface UserFeedbackMapper extends BaseMapper<UserFeedback> {

}
