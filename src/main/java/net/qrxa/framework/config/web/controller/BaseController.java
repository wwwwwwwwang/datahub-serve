package net.qrxa.framework.config.web.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.common.enums.BaseErrorStatus;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.framework.config.web.support.DateFormatConstants;
import net.qrxa.framework.config.web.support.MultiDateFormat;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

/**
 * 基础控制类，提供分页数据封装，结果返回功能
 * @author
 * @date 2018-1-3
 */
public class BaseController {

    /**
     * 初始化数据绑定器，注册自定义日期编辑器
     * 使用 DateFormatConstants 中定义的格式支持统一的日期处理
     * @param binder WebDataBinder对象，用于配置数据绑定
     */
    @InitBinder
    protected void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Date.class, new CustomDateEditor(new MultiDateFormat(), true));
    }

    /**
     * 构建成功结果
     * @param msg 成功消息
     * @param data 返回数据
     * @return Result对象，包含成功结果
     */
    public <T> Result<T> success(String msg, T data) {
        return Result.buildSuccess(msg, data);
    }

    /**
     * 构建成功结果
     * @return Result对象，包含成功结果
     */
    public <T> Result<T> success() {
        return Result.buildSuccess();
    }

    /**
     * 构建成功结果，包含数据
     * @param data 返回数据
     * @return Result对象，包含成功结果和数据
     */
    public <T> Result<T> success(T data) {
        return Result.buildSuccess(data);
    }

    /**
     * 构建只包含消息的成功结果（无数据）
     * 这是一个重载方法，主要用于返回Result<Void>类型的场景
     * 如登录、注册、退出等只需要返回成功消息而无需返回数据的场景
     *
     * @param msg 成功消息
     * @return 包含消息的Result<Void>对象
     */
    public Result<Void> success(String msg) {
        return Result.buildSuccess(msg);
    }

    /**
     * 构建失败结果
     * @param msg 失败消息
     * @param data 返回数据
     * @return Result对象，包含失败结果
     */
    public <T> Result<T> failure(String msg, T data) {
        return Result.buildFailure(msg, data);
    }

    /**
     * 构建失败结果
     * @param status 错误状态枚举
     * @param msg 错误消息
     * @return Result对象，包含失败结果
     */
    public <T> Result<T> failure(BaseErrorStatus status, String msg) {
        return Result.buildFailure(status.code(), msg);
    }

    /**
     * 构建失败结果
     * @param status 错误状态枚举
     * @return Result对象，包含失败结果
     */
    public <T> Result<T> failure(BaseErrorStatus status) {
        return Result.buildFailure(status);
    }

    /**
     * 构建失败结果
     * @return Result对象，包含失败结果
     */
    public <T> Result<T> failure() {
        return Result.buildFailure();
    }

    /**
     * 构建失败结果，包含消息
     * @param msg 错误消息
     * @return Result对象，包含失败结果和消息
     */
    public <T> Result<T> failure(String msg) {
        return Result.buildFailure(msg);
    }

    /**
     * 构建失败结果，包含数据
     * @param data 返回数据
     * @return Result对象，包含失败结果和数据
     */
    public <T> Result<T> failure(T data) {
        return Result.buildFailure(ErrorCode.INTERNAL_SERVER_ERROR, data);
    }

    /**
     * 设置分页对象的记录列表，转换类型并设置属性
     * @param page 分页对象
     * @param clazz 目标类型类
     * @param setFunction 设置属性的消费函数
     * @param <S> 原始记录类型
     * @param <R> 目标记录类型
     */
    @SuppressWarnings("unchecked")
    public <S, R> void setPage(Page<S> page, Class<R> clazz, Consumer<R> setFunction) {
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return;
        }
        List<R> dtos = BeanUtil.copyToList(page.getRecords(), clazz);
        // 类型转换是必要的，因为我们需要将R类型的列表转换为S类型的列表
        // 这里使用@SuppressWarnings注解来抑制编译器的警告
        page.setRecords((List<S>) dtos);
        dtos.forEach(setFunction);
    }
}
