package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;

/**
 * @ClassName Model
 * @Desc 模型信息
 * @Author wangjian
 * @Date 2025/9/12 15:03
 * @Version 1.0
 **/
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_model")
@Schema(description = "用户信息")
public class Model extends BaseEntity {

    /**
     * 检测模型名称
     */
    @Schema(description = "检测模型名称")
    private String name;

    /**
     * 模型路径
     */
    @Schema(description = "模型路径")
    private String path;

    /**
     * 模型描述
     */
    @Schema(description = "模型描述")
    private String description;

    /**
     * 模型输入类型
     */
    @Schema(description = "模型输入类型")
    private DataType inputType;

    /**
     * 模型输出类型
     */
    @Schema(description = "模型输出类型")
    private DataType outputType;

    /**
     * 系统提示词
     */
    @Schema(description = "系统提示词")
    private String systemPrompt;

    /**
     * 图片提示词
     */
    @Schema(description = "图片提示词")
    private String imagePrompt;

    /**
     * 模型状态
     */
    @Schema(description = "模型状态")
    private ModelStatus status;

    /**
     * 模型标签特征
     * 多个标签用逗号分隔，如：aaa,bbb,ccc
     */
    @Schema(description = "模型标签特征", example = "目标检测,YOLOv8,高精度")
    private String features;
}
