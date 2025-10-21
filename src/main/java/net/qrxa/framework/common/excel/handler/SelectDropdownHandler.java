package net.qrxa.framework.common.excel.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.model.dto.FieldOption;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.enums.ComponentType;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;

import java.util.List;
import java.util.Objects;

/**
 * SELECT类型字段下拉选择约束处理器
 * 在Excel模板中为SELECT类型的字段添加下拉列表数据验证
 *
 * @author qrxa
 */
@Slf4j
public class SelectDropdownHandler extends AbstractFieldHandler {

    public SelectDropdownHandler(List<DataField> fields) {
        super(fields);
    }

    @Override
    protected boolean canHandle(DataField field) {
        // 只处理SELECT类型且有options的字段
        return Objects.equals(field.getComponent(), ComponentType.SELECT)
                && StrUtil.isNotBlank(field.getOptions());
    }

    @Override
    protected void handleField(WriteWorkbookHolder writeWorkbookHolder,
                               WriteSheetHolder writeSheetHolder,
                               DataField field,
                               int columnIndex) {
        Sheet sheet = writeSheetHolder.getSheet();

        // 解析options为FieldOption对象列表
        List<FieldOption> fieldOptions = parseOptions(field.getOptions());

        if (CollUtil.isEmpty(fieldOptions)) {
            return;
        }

        // 创建下拉约束（使用label作为显示选项）
        String[] optionLabels = fieldOptions.stream()
                .map(FieldOption::getLabel)
                .toArray(String[]::new);

        // 添加下拉验证
        DataValidationHelper helper = sheet.getDataValidationHelper();
        addDropdownValidation(sheet, helper, columnIndex, optionLabels, field.getName());

        log.debug("为字段[{}]添加下拉约束，选项数量: {}", field.getName(), fieldOptions.size());
    }

    /**
     * 解析options字段为FieldOption对象列表
     * JSON格式示例: [{"label":"人","value":"human"},{"label":"猪","value":"pig"}]
     *
     * @param options options JSON字符串
     * @return FieldOption对象列表
     */
    private List<FieldOption> parseOptions(String options) {
        try {
            if (StrUtil.isBlank(options)) {
                return null;
            }

            // 解析为FieldOption对象列表
            return JSONUtil.toList(options, FieldOption.class);
        } catch (Exception e) {
            log.error("解析options失败: {}", options, e);
            return null;
        }
    }

    /**
     * 添加下拉数据验证
     *
     * @param sheet       工作表
     * @param helper      数据验证助手
     * @param columnIndex 列索引
     * @param options     选项数组
     * @param fieldName   字段名称（用于错误提示）
     */
    private void addDropdownValidation(Sheet sheet, DataValidationHelper helper, int columnIndex,
                                       String[] options, String fieldName) {
        // 创建下拉约束范围（从第2行到第1000行）
        CellRangeAddressList addressList = new CellRangeAddressList(FIRST_ROW, LAST_ROW, columnIndex, columnIndex);

        // 创建下拉约束
        DataValidationConstraint constraint = helper.createExplicitListConstraint(options);
        DataValidation dataValidation = helper.createValidation(constraint, addressList);

        // 设置约束属性
        dataValidation.setShowErrorBox(true);
        dataValidation.setErrorStyle(DataValidation.ErrorStyle.STOP);
        dataValidation.createErrorBox("输入错误", String.format("请从下拉列表中选择[%s]的有效值", fieldName));
        dataValidation.setSuppressDropDownArrow(true);

        // 应用约束
        sheet.addValidationData(dataValidation);
    }
}

