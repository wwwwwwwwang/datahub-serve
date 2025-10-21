package net.qrxa.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.model.enums.ComponentType;

/**
 * 数据字段查询请求
 * 用于查询数据字段的参数封装
 *
 * @author qrxa
 */
@Data
@Schema(description = "数据字段查询请求")
public class DataFieldQueryRequest {

    @Schema(description = "字段名称（模糊匹配）", example = "虫体大小")
    private String name;

    @Schema(description = "字段编码（模糊匹配）", example = "body_size")
    private String code;

    @Schema(description = "前端组件类型", example = "INPUT")
    private ComponentType component;

    @Schema(description = "是否必填", example = "true")
    private Boolean required;
}
