package net.qrxa.framework.config.web.support;

/**
 * 日期格式常量类
 * 为整个应用提供统一的日期时间格式常量
 * 
 * @author qrxa
 * @date 2024/06/13
 */
public interface DateFormatConstants {
    
    /**
     * 标准日期时间格式: yyyy-MM-dd HH:mm:ss
     */
    String STANDARD_DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    
    /**
     * 标准日期格式: yyyy-MM-dd
     */
    String STANDARD_DATE_PATTERN = "yyyy-MM-dd";
    
    /**
     * 标准时间格式: HH:mm:ss
     */
    String STANDARD_TIME_PATTERN = "HH:mm:ss";
    
    /**
     * 支持的日期格式数组，按优先级排序
     */
    String[] SUPPORTED_DATE_PATTERNS = {
        STANDARD_DATETIME_PATTERN,
        STANDARD_DATE_PATTERN,
        "yyyy/MM/dd HH:mm:ss",
        "yyyy/MM/dd",
        "yyyyMMddHHmmss",
        "yyyyMMdd"
    };
} 