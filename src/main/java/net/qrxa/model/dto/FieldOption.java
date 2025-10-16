package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 字段选项数据传输对象
 * 用于定义下拉选择框等组件的可选项
 *
 * @author qrxa
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "字段选项")
public class FieldOption {

    /**
     * 选项显示文本
     */
    @NotBlank(message = "选项标签不能为空")
    @Schema(description = "选项标签", example = "选项一")
    private String label;

    /**
     * 选项实际值
     */
    @NotBlank(message = "选项值不能为空")
    @Schema(description = "选项值", example = "option1")
    private String value;
}

