package net.qrxa.framework.common.excel.utils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.builder.ExcelWriterBuilder;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.WriteTable;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.excel.handler.CustomColumnWidthStyleStrategy;
import net.qrxa.framework.common.excel.handler.DateTimeFormatHandler;
import net.qrxa.framework.common.excel.handler.SelectDropdownHandler;
import net.qrxa.model.entity.DataField;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel工具类
 * 提供Excel导入导出的通用方法
 *
 * @author qrxa
 */
@Slf4j
public class ExcelUtils {

    /**
     * 设置下载响应头
     *
     * @param response HTTP响应
     * @param filename 文件名
     */
    public static void setExcelResponseHeader(HttpServletResponse response, String filename) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        try {
            String encodedFilename = URLEncoder.encode(filename, "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFilename + ".xlsx");
        } catch (UnsupportedEncodingException e) {
            throw new IOException("文件名编码失败", e);
        }
    }

    /**
     * 获取表头样式策略
     */
    public static HorizontalCellStyleStrategy getStyleStrategy() {
        // 表头样式
        WriteCellStyle headWriteCellStyle = new WriteCellStyle();
        headWriteCellStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        headWriteCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headWriteCellStyle.setBorderTop(BorderStyle.THIN);
        headWriteCellStyle.setBorderBottom(BorderStyle.THIN);
        headWriteCellStyle.setBorderLeft(BorderStyle.THIN);
        headWriteCellStyle.setBorderRight(BorderStyle.THIN);

        WriteFont headWriteFont = new WriteFont();
        headWriteFont.setFontName("Arial");
        headWriteFont.setFontHeightInPoints((short) 11);
        headWriteFont.setBold(true);
        headWriteCellStyle.setWriteFont(headWriteFont);

        // 内容样式
        WriteCellStyle contentWriteCellStyle = new WriteCellStyle();
        contentWriteCellStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);
        contentWriteCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        contentWriteCellStyle.setBorderTop(BorderStyle.THIN);
        contentWriteCellStyle.setBorderBottom(BorderStyle.THIN);
        contentWriteCellStyle.setBorderLeft(BorderStyle.THIN);
        contentWriteCellStyle.setBorderRight(BorderStyle.THIN);

        WriteFont contentWriteFont = new WriteFont();
        contentWriteFont.setFontName("Arial");
        contentWriteFont.setFontHeightInPoints((short) 10);
        contentWriteCellStyle.setWriteFont(contentWriteFont);

        return new HorizontalCellStyleStrategy(headWriteCellStyle, contentWriteCellStyle);
    }

    /**
     * 生成数据项导入模板的表头
     *
     * @param fields 字段列表
     * @return 表头列表
     */
    public static List<List<String>> generateImportTemplateHead(List<DataField> fields) {
        List<List<String>> headList = new ArrayList<>();

        // 固定列
        headList.add(createHead("数据项名称"));
        headList.add(createHead("图片路径"));
        headList.add(createHead("备注"));

        // 动态字段列
        for (DataField field : fields) {
            String headerName = field.getName();
            if (Boolean.TRUE.equals(field.getRequired())) {
                headerName += "(必填)";
            }
            headList.add(createHead(headerName));
        }

        return headList;
    }

    /**
     * 生成数据项导出的表头（包含ID列）
     *
     * @param fields 字段列表
     * @return 表头列表
     */
    public static List<List<String>> generateExportHead(List<DataField> fields) {
        List<List<String>> headList = new ArrayList<>();

        // 固定列
        headList.add(createHead("ID"));
        headList.add(createHead("数据项名称"));
        headList.add(createHead("图片路径"));
        headList.add(createHead("备注"));

        // 动态字段列
        for (DataField field : fields) {
            headList.add(createHead(field.getName()));
        }

        return headList;
    }

    /**
     * 创建表头单元格
     */
    private static List<String> createHead(String name) {
        List<String> head = new ArrayList<>();
        head.add(name);
        return head;
    }

    /**
     * 写入Excel到响应流（不带下拉约束）
     *
     * @param response  HTTP响应
     * @param filename  文件名
     * @param sheetName Sheet名称
     * @param head      表头
     * @param dataList  数据列表
     */
    public static void writeExcel(HttpServletResponse response, String filename, String sheetName,
                                  List<List<String>> head, List<List<Object>> dataList) throws IOException {
        writeExcel(response, filename, sheetName, head, dataList, null);
    }

    /**
     * 写入Excel到响应流（支持下拉约束）
     *
     * @param response  HTTP响应
     * @param filename  文件名
     * @param sheetName Sheet名称
     * @param head      表头
     * @param dataList  数据列表
     * @param fields    字段列表（用于添加下拉约束，可为null）
     */
    public static void writeExcel(HttpServletResponse response, String filename, String sheetName,
                                  List<List<String>> head, List<List<Object>> dataList, List<DataField> fields) throws IOException {
        setExcelResponseHeader(response, filename);

        ExcelWriter excelWriter = null;
        try {
            // 构建Excel写入器
            ExcelWriterBuilder builder = EasyExcel.write(response.getOutputStream())
                    .registerWriteHandler(getStyleStrategy())
                    // 自适应列宽（根据内容自动调整列宽，限制最小10字符，最大50字符）
                    .registerWriteHandler(new CustomColumnWidthStyleStrategy());

            // 如果提供了字段列表，添加特殊字段处理器
            if (fields != null && !fields.isEmpty()) {
                // SELECT类型：添加下拉约束
                builder.registerWriteHandler(new SelectDropdownHandler(fields));
                // DATETIME类型：设置日期时间格式
                builder.registerWriteHandler(new DateTimeFormatHandler(fields));
            }

            excelWriter = builder.build();

            WriteSheet writeSheet = EasyExcel.writerSheet(sheetName).build();
            WriteTable writeTable = EasyExcel.writerTable(0).head(head).build();

            excelWriter.write(dataList, writeSheet, writeTable);
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    }
}

