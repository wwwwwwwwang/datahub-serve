package net.qrxa.model.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

/**
 * 数据项导出VO
 * 用于Excel导出时的数据模型
 * 动态字段通过Map存储
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据项导出VO")
@ContentRowHeight(20)
@HeadRowHeight(25)
@ColumnWidth(20)
public class DataItemExportVO {

    /**
     * 数据项ID
     */
    @ExcelProperty("ID")
    @Schema(description = "数据项ID")
    private Long id;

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
    @ColumnWidth(40)
    @Schema(description = "图片路径")
    private String imagePath;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    @ColumnWidth(30)
    @Schema(description = "备注")
    private String remark;

    /**
     * 动态字段值
     * key为字段编码，value为字段值
     * 导出时会动态生成列
     */
    @Schema(description = "字段值映射")
    private Map<String, String> fieldValues;
}

