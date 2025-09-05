package net.qrxa.framework.config.mybatis.service.impl;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.BaseService;

import java.io.Serializable;
import java.util.Collection;

/**
 * 基础服务实现类
 * @author
 * @param <T>
 */
public class BaseServiceImpl<M extends BaseMapper<T>, T > extends ServiceImpl<M , T> implements BaseService<T> {

    /**
     * 使用列获取唯一对象
     * @param column 列
     * @param value 值
     * @param selectColumns 查询列
     * @return
     */
    @Override
    public T getOneByColumn(SFunction<T, ?> column, Object value,SFunction<T, ?>... selectColumns) {
        if(value==null){
            return null;
        }
        LambdaQueryWrapper<T> wrapper = Wrappers.lambdaQuery();
        if(selectColumns!=null){
            wrapper.select(selectColumns);
        }
        wrapper.eq(column,value);
        return getOne(wrapper);
    }
    /**
     * 使用 Wrapper 条件，判断记录是否存在
     * 存在 true
     * 不存在 false
     * @param queryWrapper 实体对象封装操作类 {@link com.baomidou.mybatisplus.core.conditions.query.QueryWrapper}
     * @return
     */
    @Override
    public Boolean isExist(Wrapper<T> queryWrapper) {
        return this.count(queryWrapper)>0;
    }

    @Override
    public boolean save(T entity, boolean throwEx) {
        if (throwEx) {
            ServiceAssert.state(super.save(entity), ErrorCode.OPERATION_FAILURE);
            return true;
        }
        return super.save(entity);
    }

    @Override
    public boolean saveBatch(Collection<T> entityList, boolean throwEx) {
        if (throwEx) {
            ServiceAssert.state(super.saveBatch(entityList), ErrorCode.OPERATION_FAILURE);
            return true;
        }
        return super.saveBatch(entityList);
    }

    @Override
    public boolean updateBatchById(Collection<T> entityList, boolean throwEx) {
        if (throwEx) {
            ServiceAssert.state(super.updateBatchById(entityList), ErrorCode.OPERATION_FAILURE);
            return true;
        }
        return super.updateBatchById(entityList);
    }

    @Override
    public boolean updateById(T entity, boolean throwEx) {
        if (throwEx) {
            ServiceAssert.state(super.updateById(entity), ErrorCode.OPERATION_FAILURE);
            return true;
        }
        return super.updateById(entity);
    }

    @Override
    public boolean saveOrUpdate(T entity, boolean throwEx) {
        if (throwEx) {
            ServiceAssert.state(super.saveOrUpdate(entity), ErrorCode.OPERATION_FAILURE);
            return true;
        }
        return super.saveOrUpdate(entity);
    }

    @Override
    public void removeByIdThrowEx(Serializable id) {
        ServiceAssert.state(super.removeById(id), ErrorCode.OPERATION_FAILURE);
    }

    @Override
    public boolean removeById(T entity, boolean throwEx) {
        if (throwEx) {
            ServiceAssert.state(super.removeById(entity), ErrorCode.OPERATION_FAILURE);
            return true;
        }
        return super.removeById(entity);
    }

}
