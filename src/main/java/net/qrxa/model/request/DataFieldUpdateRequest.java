package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 数据字段更新请求
 * 用于更新数据字段的参数封装
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据字段更新请求")
public class DataFieldUpdateRequest {

    @NotNull(message = "字段ID不能为空")
    @Schema(description = "字段ID", example = "1")
    private Long id;

    @Size(min = 1, max = 100, message = "字段名称长度必须在{min}-{max}个字符之间")
    @Schema(description = "字段名称", example = "虫体大小")
    private String name;

    @Size(min = 1, max = 100, message = "字段编码长度必须在{min}-{max}个字符之间")
    @Schema(description = "字段编码", example = "body_size")
    private String code;

    @Size(max = 100, message = "组件类型长度不能超过{max}个字符")
    @Schema(description = "前端组件类型", example = "input")
    private String component;

    @Schema(description = "是否必填", example = "true")
    private Boolean required;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Size(max = 500, message = "默认值长度不能超过{max}个字符")
    @Schema(description = "默认值", example = "")
    private String defaultValue;

    @Size(max = 200, message = "占位提示长度不能超过{max}个字符")
    @Schema(description = "占位提示", example = "请输入虫体大小")
    private String placeholder;

    @Schema(description = "可选项（JSON格式）", example = "[]")
    private String options;

    @Size(max = 200, message = "字段说明长度不能超过{max}个字符")
    @Schema(description = "字段说明", example = "虫体的长度和宽度信息")
    private String description;
}
