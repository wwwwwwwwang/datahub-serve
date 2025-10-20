package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.qrxa.model.enums.ComponentType;

/**
 * 数据项字段值 DTO
 * 用于数据项详情接口返回，包含字段的完整信息
 * 包含 DataField 的所有字段信息，便于前端动态渲染表单和展示数据
 *
 * @author qrxa
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "数据项字段值信息")
public class DataItemFieldValueDto {

    /**
     * 字段ID
     * 与 DataField.id 保持一致，便于 BeanUtil 自动复制
     */
    @Schema(description = "字段ID", example = "10")
    private Long id;

    /**
     * 字段名称
     * 与 DataField.name 保持一致，便于 BeanUtil 自动复制
     */
    @Schema(description = "字段名称", example = "虫体大小")
    private String name;

    /**
     * 字段编码
     * 与 DataField.code 保持一致，便于 BeanUtil 自动复制
     */
    @Schema(description = "字段编码", example = "body_size")
    private String code;

    /**
     * 前端组件类型
     * 用于前端动态渲染表单组件
     */
    @Schema(description = "前端组件类型", example = "INPUT")
    private ComponentType component;

    /**
     * 是否必填
     * 用于前端表单验证
     */
    @Schema(description = "是否必填", example = "true")
    private Boolean required;

    /**
     * 字段排序
     * 用于前端按顺序展示字段
     */
    @Schema(description = "字段排序", example = "1")
    private Integer sort;

    /**
     * 默认值
     * 用于前端表单初始化
     */
    @Schema(description = "默认值", example = "")
    private String defaultValue;

    /**
     * 占位提示
     * 用于前端表单输入框的 placeholder
     */
    @Schema(description = "占位提示", example = "请输入虫体大小")
    private String placeholder;

    /**
     * 可选项（JSON格式）
     * 用于下拉框、单选框等组件的选项数据
     */
    @Schema(description = "可选项（JSON格式）", example = "[{\"label\":\"选项1\",\"value\":\"1\"}]")
    private String options;

    /**
     * 字段说明
     * 用于前端显示字段提示信息
     */
    @Schema(description = "字段说明", example = "虫体的长度范围")
    private String description;

    /**
     * 字段值
     * 用户实际填写的值
     */
    @Schema(description = "字段值", example = "雌虫20-35cm，雄虫15-31cm")
    private String value;
}

