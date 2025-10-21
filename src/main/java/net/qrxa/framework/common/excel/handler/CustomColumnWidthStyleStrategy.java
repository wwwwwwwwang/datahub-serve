package net.qrxa.framework.common.excel.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.style.column.AbstractColumnWidthStyleStrategy;
import net.qrxa.framework.common.excel.constant.ExcelConstants;
import org.apache.poi.ss.usermodel.Cell;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 自定义列宽策略
 * 根据内容自动调整列宽，支持设置最小和最大列宽限制
 *
 * @author qrxa
 */
public class CustomColumnWidthStyleStrategy extends AbstractColumnWidthStyleStrategy {

    /**
     * 最小列宽（字符数）
     */
    private static final int MIN_COLUMN_WIDTH = ExcelConstants.Column.MIN_COLUMN_WIDTH;

    /**
     * 最大列宽（字符数）
     */
    private static final int MAX_COLUMN_WIDTH = ExcelConstants.Column.MAX_COLUMN_WIDTH;

    /**
     * 缓存每列的最大宽度
     * key: 列索引, value: 该列的最大宽度
     */
    private final Map<Integer, Integer> cache = new HashMap<>();

    @Override
    protected void setColumnWidth(WriteSheetHolder writeSheetHolder, List<WriteCellData<?>> cellDataList, Cell cell, Head head, Integer relativeRowIndex, Boolean isHead) {
        boolean needSetWidth = isHead || !cache.containsKey(cell.getColumnIndex());

        if (needSetWidth) {
            Map<Integer, Integer> maxColumnWidthMap = cache;
            Integer columnWidth = dataLength(cellDataList, cell, isHead);

            if (columnWidth >= 0) {
                // 限制在最小和最大列宽之间
                columnWidth = Math.max(columnWidth, MIN_COLUMN_WIDTH);
                columnWidth = Math.min(columnWidth, MAX_COLUMN_WIDTH);

                Integer maxColumnWidth = maxColumnWidthMap.get(cell.getColumnIndex());
                if (maxColumnWidth == null || columnWidth > maxColumnWidth) {
                    maxColumnWidthMap.put(cell.getColumnIndex(), columnWidth);
                    // 设置列宽，单位为1/256个字符宽度
                    writeSheetHolder.getSheet().setColumnWidth(cell.getColumnIndex(), columnWidth * 256);
                }
            }
        }
    }

    /**
     * 计算数据长度
     *
     * @param cellDataList 单元格数据列表
     * @param cell         单元格
     * @param isHead       是否为表头
     * @return 数据长度（字符数）
     */
    private Integer dataLength(List<WriteCellData<?>> cellDataList, Cell cell, Boolean isHead) {
        if (isHead) {
            // 表头的长度计算
            String cellValue = cell.getStringCellValue();
            if (cellValue != null && !cellValue.isEmpty()) {
                // 使用字节长度来更准确地计算中文字符
                return cellValue.getBytes().length;
            }
        } else {
            // 数据内容的长度计算
            if (cellDataList != null && !cellDataList.isEmpty()) {
                WriteCellData<?> cellData = cellDataList.get(0);
                if (cellData.getStringValue() != null) {
                    return cellData.getStringValue().getBytes().length;
                }
            }
        }
        return -1;
    }
}

