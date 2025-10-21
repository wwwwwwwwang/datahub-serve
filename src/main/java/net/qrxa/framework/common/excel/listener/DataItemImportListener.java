package net.qrxa.framework.common.excel.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.ReadCellData;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.excel.constant.ExcelConstants;
import net.qrxa.model.dto.FieldOption;
import net.qrxa.model.entity.DataField;
import net.qrxa.model.enums.ComponentType;
import net.qrxa.model.vo.DataItemImportVO;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据项导入监听器
 * 用于处理Excel读取事件和数据验证
 *
 * @author qrxa
 */
@Slf4j
public class DataItemImportListener extends AnalysisEventListener<Map<Integer, String>> {

    /**
     * 固定列索引
     */
    private static final int NAME_INDEX = ExcelConstants.ColumnIndex.NAME;
    private static final int IMAGE_PATH_INDEX = ExcelConstants.ColumnIndex.IMAGE_PATH;
    private static final int REMARK_INDEX = ExcelConstants.ColumnIndex.REMARK;
    private static final int DYNAMIC_FIELD_START_INDEX = ExcelConstants.ColumnIndex.DYNAMIC_FIELD_START;
    
    /**
     * 数据集关联的字段列表
     */
    private final List<DataField> fields;
    /**
     * 字段编码到字段的映射
     */
    private final Map<String, DataField> fieldCodeMap;

    /**
     * SELECT字段的有效选项缓存
     * key: 字段编码, value: label到value的映射
     */
    private final Map<String, Map<String, String>> selectOptionsCache;
    /**
     * 解析结果列表
     */
    private final List<DataItemImportVO> resultList = new ArrayList<>();

    /**
     * 当前行号
     */
    private int currentRowNum = 0;

    public DataItemImportListener(List<DataField> fields) {
        this.fields = fields;
        this.fieldCodeMap = new HashMap<>();
        this.selectOptionsCache = new HashMap<>();
        
        for (DataField field : fields) {
            fieldCodeMap.put(field.getCode(), field);

            // 缓存SELECT字段的有效选项（label到value的映射）
            if (Objects.equals(field.getComponent(), ComponentType.SELECT) && StrUtil.isNotBlank(field.getOptions())) {
                Map<String, String> labelToValueMap = parseOptionsToMap(field.getOptions());
                if (Objects.nonNull(labelToValueMap) && !labelToValueMap.isEmpty()) {
                    selectOptionsCache.put(field.getCode(), labelToValueMap);
                }
            }
        }
    }

    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        // 验证表头
        log.info("解析到表头数据: {}", headMap);
    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        currentRowNum++;

        DataItemImportVO importVO = new DataItemImportVO();
        importVO.setRowNum(currentRowNum);
        importVO.setValid(true);

        StringBuilder errorMsg = new StringBuilder();

        try {
            // 解析固定列
            importVO.setName(data.get(NAME_INDEX));
            importVO.setImagePath(data.get(IMAGE_PATH_INDEX));
            importVO.setRemark(data.get(REMARK_INDEX));

            // 解析动态字段列
            Map<String, String> fieldValues = new HashMap<>();
            for (int i = 0; i < fields.size(); i++) {
                DataField field = fields.get(i);
                String value = data.get(DYNAMIC_FIELD_START_INDEX + i);

                // 验证必填字段
                if (Boolean.TRUE.equals(field.getRequired()) && StringUtils.isBlank(value)) {
                    errorMsg.append(String.format("[%s]不能为空; ", field.getName()));
                    importVO.setValid(false);
                }

                // 验证SELECT类型字段的值必须在options中，并将label转换为value
                String finalValue = value;
                if (StringUtils.isNotBlank(value) && Objects.equals(field.getComponent(), ComponentType.SELECT)) {
                    Map<String, String> labelToValueMap = selectOptionsCache.get(field.getCode());
                    if (Objects.nonNull(labelToValueMap) && !labelToValueMap.isEmpty()) {
                        String trimmedValue = value.trim();
                        if (labelToValueMap.containsKey(trimmedValue)) {
                            // 将label转换为value存储
                            finalValue = labelToValueMap.get(trimmedValue);
                        } else {
                            // 值不在有效选项中
                            String validLabels = String.join(", ", labelToValueMap.keySet());
                            errorMsg.append(String.format("[%s]的值[%s]不在允许的选项中，有效选项: %s; ",
                                    field.getName(), trimmedValue, validLabels));
                            importVO.setValid(false);
                        }
                    }
                }

                // 验证DATETIME类型字段的格式
                if (StringUtils.isNotBlank(value) && Objects.equals(field.getComponent(), ComponentType.DATETIME)) {
                    String trimmedValue = value.trim();
                    String standardizedDateTime = validateAndStandardizeDateTime(trimmedValue);
                    if (Objects.isNull(standardizedDateTime)) {
                        errorMsg.append(String.format("[%s]的日期时间格式不正确，支持格式: %s 或 %s; ",
                                field.getName(),
                                ExcelConstants.DateTime.STANDARD_FORMAT,
                                ExcelConstants.DateTime.STANDARD_DATE_FORMAT));
                        importVO.setValid(false);
                    } else {
                        // 使用标准化后的日期时间格式
                        finalValue = standardizedDateTime;
                    }
                }

                fieldValues.put(field.getCode(), finalValue);
            }
            importVO.setFieldValues(fieldValues);

            // 验证数据项名称
            if (StringUtils.isBlank(importVO.getName())) {
                errorMsg.append("数据项名称不能为空; ");
                importVO.setValid(false);
            } else if (importVO.getName().length() > 200) {
                errorMsg.append("数据项名称长度不能超过200个字符; ");
                importVO.setValid(false);
            }

            // 验证图片路径长度
            if (StringUtils.isNotBlank(importVO.getImagePath()) && importVO.getImagePath().length() > 500) {
                errorMsg.append("图片路径长度不能超过500个字符; ");
                importVO.setValid(false);
            }

            // 验证备注长度
            if (StringUtils.isNotBlank(importVO.getRemark()) && importVO.getRemark().length() > 1000) {
                errorMsg.append("备注长度不能超过1000个字符; ");
                importVO.setValid(false);
            }

            if (errorMsg.length() > 0) {
                importVO.setErrorMsg(errorMsg.toString());
            }

        } catch (Exception e) {
            log.error("解析第{}行数据失败: {}", currentRowNum, e.getMessage());
            importVO.setValid(false);
            importVO.setErrorMsg("数据解析失败: " + e.getMessage());
        }

        resultList.add(importVO);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("所有数据解析完成，共{}行", resultList.size());
    }

    /**
     * 获取解析结果
     */
    public List<DataItemImportVO> getResultList() {
        return resultList;
    }

    /**
     * 获取有效行数
     */
    public int getValidRows() {
        return (int) resultList.stream().filter(DataItemImportVO::getValid).count();
    }

    /**
     * 获取错误行数
     */
    public int getErrorRows() {
        return (int) resultList.stream().filter(vo -> !vo.getValid()).count();
    }

    /**
     * 解析options字段为label到value的映射
     * JSON格式示例: [{"label":"人","value":"human"},{"label":"猪","value":"pig"}]
     *
     * @param options options JSON字符串
     * @return label到value的映射
     */
    private Map<String, String> parseOptionsToMap(String options) {
        try {
            if (StrUtil.isBlank(options)) {
                return null;
            }

            // 解析为FieldOption对象列表
            List<FieldOption> fieldOptions = JSONUtil.toList(options, FieldOption.class);

            if (CollUtil.isEmpty(fieldOptions)) {
                return null;
            }

            // 构建label到value的映射
            return fieldOptions.stream()
                    .filter(option -> Objects.nonNull(option)
                            && StrUtil.isNotBlank(option.getLabel())
                            && StrUtil.isNotBlank(option.getValue()))
                    .collect(Collectors.toMap(FieldOption::getLabel, FieldOption::getValue, (v1, v2) -> v1));

        } catch (Exception e) {
            log.error("解析options失败: {}", options, e);
            return null;
        }
    }

    /**
     * 验证并标准化日期时间格式
     * 支持多种常见格式，统一转换为 yyyy-MM-dd HH:mm:ss 格式
     *
     * @param dateTimeStr 日期时间字符串
     * @return 标准化后的日期时间字符串，格式错误返回null
     */
    private String validateAndStandardizeDateTime(String dateTimeStr) {
        if (StrUtil.isBlank(dateTimeStr)) {
            return null;
        }

        String trimmed = dateTimeStr.trim();

        // 尝试使用各种格式解析
        for (DateTimeFormatter formatter : ExcelConstants.DateTime.SUPPORTED_FORMATTERS) {
            try {
                LocalDateTime dateTime;

                // 判断是否只有日期没有时间
                if (trimmed.length() == 10 && (trimmed.contains("-") || trimmed.contains("/"))) {
                    // 只有日期，补充时间为 00:00:00
                    String normalizedDate = trimmed.replace("/", "-") + ExcelConstants.DateTime.DEFAULT_TIME_SUFFIX;
                    dateTime = LocalDateTime.parse(normalizedDate, ExcelConstants.DateTime.STANDARD_FORMATTER);
                } else {
                    // 有完整的日期时间
                    dateTime = LocalDateTime.parse(trimmed, formatter);
                }

                // 转换为标准格式
                return dateTime.format(ExcelConstants.DateTime.STANDARD_FORMATTER);

            } catch (DateTimeParseException e) {
                // 当前格式不匹配，尝试下一个
                continue;
            }
        }

        // 所有格式都不匹配
        log.debug("日期时间格式验证失败: {}", dateTimeStr);
        return null;
    }
}

