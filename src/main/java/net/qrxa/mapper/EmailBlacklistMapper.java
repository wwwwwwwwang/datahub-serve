package net.qrxa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.qrxa.model.entity.EmailBlacklist;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmailBlacklistMapper extends BaseMapper<EmailBlacklist> {
} 