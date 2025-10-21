package net.qrxa.framework.common.excel.handler;

import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.excel.constant.ExcelConstants;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.enums.ComponentType;
import org.apache.poi.ss.usermodel.*;

import java.util.List;
import java.util.Objects;

/**
 * DATETIME类型字段格式处理器
 * 为DATETIME类型的字段设置Excel单元格日期时间格式
 *
 * @author qrxa
 */
@Slf4j
public class DateTimeFormatHandler extends AbstractFieldHandler {

    public DateTimeFormatHandler(List<DataField> fields) {
        super(fields);
    }

    @Override
    protected boolean canHandle(DataField field) {
        // 只处理DATETIME类型
        return Objects.equals(field.getComponent(), ComponentType.DATETIME);
    }

    @Override
    protected void handleField(WriteWorkbookHolder writeWorkbookHolder,
                               WriteSheetHolder writeSheetHolder,
                               DataField field,
                               int columnIndex) {
        Sheet sheet = writeSheetHolder.getSheet();
        Workbook workbook = writeWorkbookHolder.getWorkbook();

        // 创建日期时间单元格样式
        CellStyle dateTimeStyle = createDateTimeStyle(workbook);

        // 为该列的所有数据行设置日期时间格式
        applyDateTimeFormat(sheet, columnIndex, dateTimeStyle);

        log.debug("为字段[{}]设置日期时间格式", field.getName());
    }

    /**
     * 创建日期时间单元格样式
     *
     * @param workbook 工作簿
     * @return 日期时间样式
     */
    private CellStyle createDateTimeStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();

        // 设置日期时间格式
        DataFormat format = workbook.createDataFormat();
        style.setDataFormat(format.getFormat(ExcelConstants.DateTime.EXCEL_CELL_FORMAT));

        // 设置边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        // 设置对齐
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }

    /**
     * 为指定列应用日期时间格式
     *
     * @param sheet         工作表
     * @param columnIndex   列索引
     * @param dateTimeStyle 日期时间样式
     */
    private void applyDateTimeFormat(Sheet sheet, int columnIndex, CellStyle dateTimeStyle) {
        // 为数据行（第2行到第1000行）设置样式
        for (int rowIndex = FIRST_ROW; rowIndex <= LAST_ROW; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (Objects.isNull(row)) {
                row = sheet.createRow(rowIndex);
            }

            Cell cell = row.getCell(columnIndex);
            if (Objects.isNull(cell)) {
                cell = row.createCell(columnIndex);
            }

            cell.setCellStyle(dateTimeStyle);
        }
    }
}

