package net.qrxa.model.entity;

import com.alibaba.fastjson2.JSON;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.qrxa.framework.config.mybatis.entity.BaseEntity;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;
import net.qrxa.model.enums.TranslatorType;

import java.util.Collections;
import java.util.List;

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
@Schema(description = "模型信息")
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

    // ==================== 推理配置字段 (新增) ====================

    /**
     * 翻译器类型
     * 用于决定模型的后处理方式
     */
    @Schema(description = "翻译器类型", example = "YOLO_V8")
    private TranslatorType translatorType;

    /**
     * 模型输入宽度
     */
    @Schema(description = "模型输入宽度", example = "640")
    private Integer inputWidth;

    /**
     * 模型输入高度
     */
    @Schema(description = "模型输入高度", example = "640")
    private Integer inputHeight;

    /**
     * 归一化均值 (JSON数组格式)
     * 例如: "[0.485, 0.456, 0.406]" (ImageNet标准)
     */
    @Schema(description = "归一化均值JSON", example = "[0.485, 0.456, 0.406]")
    private String inputMean;

    /**
     * 归一化标准差 (JSON数组格式)
     * 例如: "[0.229, 0.224, 0.225]" (ImageNet标准)
     */
    @Schema(description = "归一化标准差JSON", example = "[0.229, 0.224, 0.225]")
    private String inputStd;

    /**
     * 置信度阈值
     */
    @Schema(description = "置信度阈值", example = "0.4")
    private Float confThreshold;

    /**
     * NMS阈值 (仅检测模型使用)
     */
    @Schema(description = "NMS阈值", example = "0.45")
    private Float nmsThreshold;

    /**
     * 类别标签 (JSON数组格式)
     * 例如: "[\"cat\", \"dog\", \"bird\"]"
     */
    @Schema(description = "类别标签JSON", example = "[\"health\", \"disease\"]")
    private String classLabels;

    // ==================== 辅助方法 ====================

    /**
     * 获取输入宽度，如果为空则返回默认值 640
     */
    public int getInputWidthOrDefault() {
        return inputWidth != null ? inputWidth : 640;
    }

    /**
     * 获取输入高度，如果为空则返回默认值 640
     */
    public int getInputHeightOrDefault() {
        return inputHeight != null ? inputHeight : 640;
    }

    /**
     * 获取置信度阈值，如果为空则返回默认值 0.4
     */
    public float getConfThresholdOrDefault() {
        return confThreshold != null ? confThreshold : 0.4f;
    }

    /**
     * 获取NMS阈值，如果为空则返回默认值 0.45
     */
    public float getNmsThresholdOrDefault() {
        return nmsThreshold != null ? nmsThreshold : 0.45f;
    }

    /**
     * 获取翻译器类型，如果为空则返回默认值 RAW
     */
    public TranslatorType getTranslatorTypeOrDefault() {
        return translatorType != null ? translatorType : TranslatorType.RAW;
    }

    /**
     * 解析归一化均值数组
     * 
     * @return 归一化均值数组，如果解析失败返回 null
     */
    public float[] parseMeanArray() {
        if (StrUtil.isBlank(inputMean)) {
            return null;
        }
        try {
            List<Float> list = JSON.parseArray(inputMean, Float.class);
            float[] result = new float[list.size()];
            for (int i = 0; i < list.size(); i++) {
                result[i] = list.get(i);
            }
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解析归一化标准差数组
     * 
     * @return 归一化标准差数组，如果解析失败返回 null
     */
    public float[] parseStdArray() {
        if (StrUtil.isBlank(inputStd)) {
            return null;
        }
        try {
            List<Float> list = JSON.parseArray(inputStd, Float.class);
            float[] result = new float[list.size()];
            for (int i = 0; i < list.size(); i++) {
                result[i] = list.get(i);
            }
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解析类别标签列表
     * 
     * @return 类别标签列表，如果解析失败返回空列表
     */
    public List<String> parseClassLabels() {
        if (StrUtil.isBlank(classLabels)) {
            return Collections.emptyList();
        }
        try {
            return JSON.parseArray(classLabels, String.class);
        } catch (Exception e) {
            // 临时调试日志
            System.err.println("解析标签失败: " + classLabels + " Error: " + e.getMessage());
            return Collections.emptyList();
        }
    }
}
