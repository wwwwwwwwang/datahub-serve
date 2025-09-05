package net.qrxa.framework.config.mybatis.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.config.mybatis.constant.BaseEntityConstant;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import org.apache.ibatis.reflection.MetaObject;

import java.util.Date;

/**
 * MyBatis-Plus自动填充处理器
 * 用于自动填充创建和更新的相关字段
 */
@Slf4j
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 新增时自动填充
     *
     * @param metaObject 元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        try {
            log.info("开始执行新增自动填充，metaObject：{}", metaObject.getOriginalObject().getClass().getSimpleName());
            Date now = new Date();
            Long userId = getCurrentUserId();
            log.debug("自动填充 - 当前用户ID：{}", userId);

            // 创建时间
            setFieldValByName(BaseEntityConstant.CREATE_TIME, now, metaObject);
            log.debug("自动填充 - 创建时间：{}", now);
            
            // 更新时间
            setFieldValByName(BaseEntityConstant.UPDATE_TIME, now, metaObject);
            log.debug("自动填充 - 更新时间：{}", now);
            
            // 创建人
            setFieldValByName(BaseEntityConstant.CREATE_BY, userId, metaObject);
            log.debug("自动填充 - 创建人：{}", userId);
            
            // 更新人
            setFieldValByName(BaseEntityConstant.UPDATE_BY, userId, metaObject);
            log.debug("自动填充 - 更新人：{}", userId);
            
            // 版本号初始化
            setFieldValByName(BaseEntityConstant.VERSION, 0, metaObject);
            log.debug("自动填充 - 版本号：{}", 0);
            
            log.info("新增自动填充完成");
        } catch (Exception e) {
            log.error("自动填充字段异常", e);
            throw new RuntimeException("自动填充字段异常", e);
        }
    }

    /**
     * 更新时自动填充
     *
     * @param metaObject 元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        try {
            log.info("开始执行更新自动填充，metaObject：{}", metaObject.getOriginalObject().getClass().getSimpleName());
            Date now = new Date();
            Long userId = getCurrentUserId();
            log.debug("自动填充 - 当前用户ID：{}", userId);
            
            // 更新时间 - 使用setFieldValByName强制更新
            setFieldValByName(BaseEntityConstant.UPDATE_TIME, now, metaObject);
            log.debug("自动填充 - 更新时间：{}", now);
            
            // 更新人 - 使用setFieldValByName强制更新
            setFieldValByName(BaseEntityConstant.UPDATE_BY, userId, metaObject);
            log.debug("自动填充 - 更新人：{}", userId);
            
            log.info("更新自动填充完成");
        } catch (Exception e) {
            log.error("自动填充字段异常", e);
            throw new RuntimeException("自动填充字段异常", e);
        }
    }

    /**
     * 获取当前用户ID
     * 如果获取失败则返回系统用户ID
     *
     * @return 用户ID
     */
    private Long getCurrentUserId() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId == null) {
                log.warn("获取当前用户ID为空，使用系统用户ID");
                return SystemConstants.SYSTEM_USER_ID;
            }
            return userId;
        } catch (Exception e) {
            log.warn("获取当前用户ID失败，使用系统用户ID: {}", e.getMessage());
            return SystemConstants.SYSTEM_USER_ID;
        }
    }
} 