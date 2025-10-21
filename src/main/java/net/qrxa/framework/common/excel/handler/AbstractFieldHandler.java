package net.qrxa.framework.common.excel.handler;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.excel.constant.ExcelConstants;
import net.qrxa.model.entity.DataField;

import java.util.List;

/**
 * 字段处理器抽象基类
 * 提供通用的字段遍历和处理框架
 * <p>
 * 子类只需实现两个方法：
 * 1. canHandle() - 判断是否可以处理该字段
 * 2. handleField() - 具体的字段处理逻辑
 *
 * @author qrxa
 */
@Slf4j
public abstract class AbstractFieldHandler implements SheetWriteHandler {

    /**
     * 固定列数量（数据项名称、图片路径、备注）
     */
    protected static final int FIXED_COLUMN_COUNT = ExcelConstants.Column.FIXED_COLUMN_COUNT;

    /**
     * 处理起始行（从第2行开始，第1行是表头）
     */
    protected static final int FIRST_ROW = ExcelConstants.Validation.FIRST_DATA_ROW;

    /**
     * 处理结束行（默认1000行）
     */
    protected static final int LAST_ROW = ExcelConstants.Validation.LAST_DATA_ROW;

    /**
     * 字段列表
     */
    protected final List<DataField> fields;

    protected AbstractFieldHandler(List<DataField> fields) {
        this.fields = fields;
    }

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {
        // 遍历字段，对符合条件的字段进行处理
        for (int i = 0; i < fields.size(); i++) {
            DataField field = fields.get(i);
            int columnIndex = FIXED_COLUMN_COUNT + i;

            // 判断是否可以处理该字段
            if (canHandle(field)) {
                try {
                    // 调用子类的具体处理逻辑
                    handleField(writeWorkbookHolder, writeSheetHolder, field, columnIndex);
                } catch (Exception e) {
                    log.error("处理字段[{}]失败: {}", field.getName(), e.getMessage(), e);
                }
            }
        }
    }

    /**
     * 判断是否可以处理该字段
     * 子类实现该方法来决定处理哪些字段
     *
     * @param field 字段
     * @return true-可以处理，false-不处理
     */
    protected abstract boolean canHandle(DataField field);

    /**
     * 处理字段的具体逻辑
     * 子类实现该方法来定义具体的处理逻辑
     *
     * @param writeWorkbookHolder 工作簿持有者
     * @param writeSheetHolder    工作表持有者
     * @param field               字段
     * @param columnIndex         列索引
     */
    protected abstract void handleField(WriteWorkbookHolder writeWorkbookHolder,
                                        WriteSheetHolder writeSheetHolder,
                                        DataField field,
                                        int columnIndex);
}

