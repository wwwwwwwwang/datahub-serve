package net.qrxa.framework.config.web.support;

import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 支持多种日期格式的DateFormat实现类
 * 本类继承自DateFormat，可以处理多个日期格式，尝试使用每个格式进行日期格式化和解析
 */
public class MultiDateFormat extends DateFormat {

    // 存储多种日期格式的列表
    private List<SimpleDateFormat> dateFormats = new ArrayList<>(0);

    /**
     * 构造函数，接受可变数量的日期格式参数
     * 如果没有提供任何格式，则使用默认的格式
     * @param formats 日期格式字符串数组
     */
    public MultiDateFormat(String... formats) {
        // 如果未提供格式或格式为空，则使用默认的日期格式
        if (Objects.isNull(formats) || formats.length == 0) {
            // 使用 DateFormatConstants 中定义的支持格式
            for (String format : DateFormatConstants.SUPPORTED_DATE_PATTERNS) {
                dateFormats.add(new SimpleDateFormat(format));
            }
        } else {
            // 遍历提供的格式，创建SimpleDateFormat实例并添加到列表中
            for (String format : formats) {
                dateFormats.add(new SimpleDateFormat(format));
            }
        }
    }

    /**
     * 格式化日期，尝试使用每个日期格式直到成功
     * @param date 要格式化的日期
     * @param toAppendTo 存储格式化结果的StringBuffer
     * @param fieldPosition 用于指示格式化部分的位置
     * @return 格式化后的日期字符串
     */
    @Override
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
        // 遍历每个日期格式，尝试格式化日期
        for (final DateFormat dateFormat : dateFormats) {
            try{
                String res;
                // 如果格式化成功，则将结果追加到toAppendTo中并返回
                if (Objects.nonNull((res = dateFormat.format(date)))) {
                    toAppendTo.append(res);
                    return toAppendTo;
                }
            }catch (Exception e){
                // 捕获异常，尝试下一个日期格式
            }
        }
        // 如果所有格式都失败，则返回原始的StringBuffer
        return toAppendTo;
    }

    /**
     * 解析日期字符串，尝试使用每个日期格式直到成功
     * @param source 日期字符串
     * @param pos 解析位置，用于指示解析开始的位置
     * @return 解析后的日期对象，如果解析失败则返回null
     */
    @Override
    public Date parse(String source, ParsePosition pos) {
        Date res = null;
        // 遍历每个日期格式，尝试解析日期字符串
        for (final DateFormat dateFormat : dateFormats) {
            if (Objects.nonNull((res = dateFormat.parse(source, pos)))) {
                // 如果解析成功，则返回解析后的日期对象
                return res;
            }
        }
        // 如果所有格式都解析失败，则返回null
        return null;
    }
}
