package net.qrxa.framework.common.excel.constant;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * Excel相关常量定义
 *
 * @author qrxa
 */
public class ExcelConstants {

    private ExcelConstants() {
        throw new IllegalStateException("Constant class");
    }

    /**
     * 日期时间格式常量
     */
    public static class DateTime {

        /**
         * Excel单元格日期时间格式（POI格式，用于设置Excel单元格样式）
         * 注意：POI使用的是Excel格式，月份和小时的大小写与Java不同
         */
        public static final String EXCEL_CELL_FORMAT = "yyyy-mm-dd hh:mm:ss";

        /**
         * 标准日期时间格式（Java格式，用于数据解析和存储）
         */
        public static final String STANDARD_FORMAT = "yyyy-MM-dd HH:mm:ss";

        /**
         * 标准日期格式（仅日期，不含时间）
         */
        public static final String STANDARD_DATE_FORMAT = "yyyy-MM-dd";

        /**
         * 默认时间后缀（当用户只输入日期时，自动补充的时间部分）
         */
        public static final String DEFAULT_TIME_SUFFIX = " 00:00:00";

        /**
         * 支持的日期时间格式列表（用于解析用户输入的多种日期时间格式）
         * 按优先级排序，优先匹配更完整的格式
         */
        public static final List<DateTimeFormatter> SUPPORTED_FORMATTERS = Arrays.asList(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),  // 标准格式：2024-01-01 12:00:00
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),     // 短时间格式：2024-01-01 12:00
                DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"),  // 斜杠分隔：2024/01/01 12:00:00
                DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"),     // 斜杠短格式：2024/01/01 12:00
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),           // 仅日期：2024-01-01
                DateTimeFormatter.ofPattern("yyyy/MM/dd")            // 斜杠日期：2024/01/01
        );

        /**
         * 标准日期时间格式化器（用于统一输出格式）
         */
        public static final DateTimeFormatter STANDARD_FORMATTER =
                DateTimeFormatter.ofPattern(STANDARD_FORMAT);

        /**
         * 标准日期格式化器（用于仅日期输出）
         */
        public static final DateTimeFormatter STANDARD_DATE_FORMATTER =
                DateTimeFormatter.ofPattern(STANDARD_DATE_FORMAT);

        private DateTime() {
            throw new IllegalStateException("Constant class");
        }
    }

    /**
     * 数据验证相关常量
     */
    public static class Validation {

        /**
         * 下拉列表最大选项数量
         */
        public static final int MAX_DROPDOWN_OPTIONS = 100;

        /**
         * 数据验证起始行（第2行开始，第1行是表头）
         */
        public static final int FIRST_DATA_ROW = 1;

        /**
         * 数据验证结束行（默认支持1000行数据）
         */
        public static final int LAST_DATA_ROW = 1000;

        private Validation() {
            throw new IllegalStateException("Constant class");
        }
    }

    /**
     * 列相关常量
     */
    public static class Column {

        /**
         * 固定列数量（数据项名称、图片路径、备注）
         */
        public static final int FIXED_COLUMN_COUNT = 3;

        /**
         * 自适应列宽 - 最小宽度（字符数）
         */
        public static final int MIN_COLUMN_WIDTH = 10;

        /**
         * 自适应列宽 - 最大宽度（字符数）
         */
        public static final int MAX_COLUMN_WIDTH = 50;

        private Column() {
            throw new IllegalStateException("Constant class");
        }
    }

    /**
     * 固定列索引（用于数据导入）
     */
    public static class ColumnIndex {

        /**
         * 数据项名称列索引
         */
        public static final int NAME = 0;

        /**
         * 图片路径列索引
         */
        public static final int IMAGE_PATH = 1;

        /**
         * 备注列索引
         */
        public static final int REMARK = 2;

        /**
         * 动态字段起始列索引
         */
        public static final int DYNAMIC_FIELD_START = 3;

        private ColumnIndex() {
            throw new IllegalStateException("Constant class");
        }
    }
}

