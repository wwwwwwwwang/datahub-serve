package net.qrxa.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;

/**
 * @ClassName ModelCheckLog
 * @Desc 模型检测记录信息
 * @Author wangjian
 * @Date 2024/01/01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("sys_model_check_log")
@Schema(description = "模型检测记录信息")
public class ModelCheckLog extends BaseEntity {

    /**
     * 模型名称
     */
    @Schema(description = "模型名称", example = "yolov8n.pt")
    private String modelName;

    /**
     * 模型路径
     */
    @Schema(description = "模型路径", example = "/models/yolov8n.pt")
    private String modelPath;

    /**
     * 输入
     */
    @Schema(description = "输入", example = "{\"image\": \"base64_data\"}")
    @TableField("`input`")
    private String input;

    /**
     * 输出
     */
    @Schema(description = "输出", example = "{\"detections\": [{\"class\": \"person\", \"confidence\": 0.95}]}")
    @TableField("`output`")
    private String output;

    /**
     * 检测结果图片
     */
    @Schema(description = "检测结果图片", example = "/results/result_20240101_123456.jpg")
    private String resultImage;
}
