package net.qrxa.framework.common.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 模板工具类
 */
@Slf4j
public class TemplateUtils {
    // 匹配${date,'format'}形式的正则表达式
    private static final Pattern DATE_PATTERN = Pattern.compile("\\$\\{date,\\s*'([^']*)'\\}");
    public static TemplateConfig templateConfig=new TemplateConfig();


    /**
     * 模板解析
     * @param template 模板
     * @param dict 数据
     * @return
     */
    public static String render(String template , Map dict){
        if(StrUtil.isBlank(template)||dict==null){
            return template;
        }
        TemplateEngine engine = TemplateUtil.createEngine(templateConfig);
        Template templ = engine.getTemplate(template);
        return templ.render(dict);
    }

//    /**
//     * 模板解析
//     * @param template 模板
//     * @param dict 数据
//     * @return 解析后的字符串
//     */
//    public static String render(String template, Map dict) {
//        if (StrUtil.isBlank(template) || dict == null) {
//            return template;
//        }
//
//        String result = template;
//
//        // 处理日期格式化
//        if (dict.containsKey("date") && dict.get("date") instanceof Date) {
//            Date date = (Date) dict.get("date");
//            Matcher matcher = DATE_PATTERN.matcher(result);
//            StringBuffer sb = new StringBuffer();
//
//            while (matcher.find()) {
//                String format = matcher.group(1);
//                String formattedDate = DateUtil.format(date, format);
//                matcher.appendReplacement(sb, formattedDate);
//            }
//            matcher.appendTail(sb);
//            result = sb.toString();
//        }
//
//        // 处理其他简单变量
//        for (Object key : dict.keySet()) {
//            String placeholder = "${" + key + "}";
//            if (result.contains(placeholder)) {
//                Object value = dict.get(key);
//                result = result.replace(placeholder, value != null ? value.toString() : "");
//            }
//        }
//
//        return result;
//    }

    /**
     * 解析并处理目录路径，执行模板变量替换和路径标准化
     * @param directory 需要解析的原始目录路径 avatar/${date,'yyyyMM'} =》 avatar/202310
     * @return 处理后的目录路径（若输入为空则返回原值）
     */
    public static String parse(String directory) {
        if (StrUtil.isNotBlank(directory)) {
            // 执行模板渲染和路径标准化处理
            try {
                directory = TemplateUtils.render(directory, Dict.create().set("date", new Date()));
                directory = FileUtil.normalize(directory);
            } catch (Exception e) {
                // 捕获并记录解析过程中的异常
                log.error("模板解析异常", e);
            }
        }
        return directory;
    }
}
