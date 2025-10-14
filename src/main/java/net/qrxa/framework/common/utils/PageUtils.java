package net.qrxa.framework.common.utils;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页工具类
 *
 * @author qrxa
 */
public class PageUtils {

    /**
     * 将Page<Source>转换为Page<Target>（内部使用）
     *
     * @param sourcePage 源分页对象
     * @param converter  转换函数
     * @param <S>        源类型
     * @param <T>        目标类型
     * @return 转换后的分页对象
     */
    private static <S, T> Page<T> convert(Page<S> sourcePage, Function<S, T> converter) {
        Page<T> targetPage = new Page<>(sourcePage.getCurrent(), sourcePage.getSize(), sourcePage.getTotal());
        List<T> targetRecords = sourcePage.getRecords().stream()
                .map(converter)
                .collect(Collectors.toList());
        targetPage.setRecords(targetRecords);
        return targetPage;
    }

    /**
     * 将Page<Source>转换为Page<Target>，使用BeanUtil进行属性复制
     *
     * @param sourcePage  源分页对象
     * @param targetClass 目标类型
     * @param <S>         源类型
     * @param <T>         目标类型
     * @return 转换后的分页对象
     */
    public static <S, T> Page<T> convert(Page<S> sourcePage, Class<T> targetClass) {
        return convert(sourcePage, source -> {
            T target = BeanUtil.toBean(source, targetClass);
            return target;
        });
    }

}
