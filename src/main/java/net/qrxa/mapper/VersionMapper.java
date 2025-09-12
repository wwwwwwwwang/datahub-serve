package net.qrxa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.qrxa.model.entity.AppVersion;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应用版本管理Mapper接口
 *
 * @date 2024/01/01
 */
@Mapper
public interface AppVersionMapper extends BaseMapper<AppVersion> {
}
