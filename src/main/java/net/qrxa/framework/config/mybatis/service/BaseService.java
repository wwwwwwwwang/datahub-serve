package net.qrxa.framework.config.mybatis.service;


import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Collection;

/**
 * 基础服务类
 * @author
 * @param <T>
 */
public interface BaseService<T> extends IService<T> {

    /**
     * 使用列获取唯一对象
     * @param column 列
     * @param value 值
     * @param selectColumns 查询列
     * @return
     */
    T getOneByColumn(SFunction<T, ?> column, Object value,SFunction<T, ?>... selectColumns);
    /**
     * 使用 Wrapper 条件，判断记录是否存在
     *
     * @param queryWrapper 实体对象封装操作类 {@link com.baomidou.mybatisplus.core.conditions.query.QueryWrapper}
     * @return
     */
    Boolean isExist(Wrapper<T> queryWrapper);

    /**
     * 插入
     *
     * @param entity  实体
     * @param throwEx 插入失败是否抛出异常
     * @return
     */
    boolean save(T entity, boolean throwEx);

    /**
     * 插入（批量）
     *
     * @param entityList 实体对象集合
     * @param throwEx    插入失败是否抛出异常
     */
    boolean saveBatch(Collection<T> entityList, boolean throwEx);

    /**
     * 根据ID 批量更新
     *
     * @param entityList 实体对象集合
     * @param throwEx    批量更新失败是否抛出异常
     */
    boolean updateBatchById(Collection<T> entityList, boolean throwEx);

    /**
     * 根据 ID 选择修改
     *
     * @param entity  实体对象
     * @param throwEx 修改失败是否抛出异常
     */
    boolean updateById(T entity, boolean throwEx);

    /**
     * TableId 注解存在更新记录，否插入一条记录
     *
     * @param entity  实体对象
     * @param throwEx 失败是否抛出异常
     */
    boolean saveOrUpdate(T entity, boolean throwEx);

    /**
     * 根据 ID 删除 失败抛出异常
     *
     * @param id 主键ID
     */
    void removeByIdThrowEx(Serializable id);

    /**
     * 根据实体(ID)删除
     *
     * @param entity  实体
     * @param throwEx 失败是否抛出异常
     * @since 3.4.4
     */
    boolean removeById(T entity, boolean throwEx);


}
