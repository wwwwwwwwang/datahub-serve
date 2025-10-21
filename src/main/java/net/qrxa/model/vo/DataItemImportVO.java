package net.qrxa.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 数据项导入VO
 * 用于Excel导入时的数据模型
 * 动态字段通过Map存储
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据项导入VO")
public class DataItemImportVO {

    /**
     * 行号（不导入，仅用于错误提示）
     */
    @Schema(description = "行号")
    private Integer rowNum;

    /**
     * 数据项名称
     */
    @ExcelProperty("数据项名称")
    @Schema(description = "数据项名称")
    private String name;

    /**
     * 图片路径
     */
    @ExcelProperty("图片路径")
    @Schema(description = "图片路径")
    private String imagePath;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    @Schema(description = "备注")
    private String remark;

    /**
     * 动态字段值
     * key为字段编码，value为字段值
     */
    @Schema(description = "字段值映射")
    private Map<String, String> fieldValues;

    /**
     * 验证错误信息
     */
    @Schema(description = "错误信息")
    private String errorMsg;

    /**
     * 是否验证通过
     */
    @Schema(description = "是否验证通过")
    private Boolean valid = true;
}

