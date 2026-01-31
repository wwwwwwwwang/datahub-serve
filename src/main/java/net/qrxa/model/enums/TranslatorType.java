package net.qrxa.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 翻译器类型枚举
 * 用于定义模型推理的后处理类型
 *
 * @author wangjian
 * @date 2026/01/30
 */
@Getter
@AllArgsConstructor
@Schema(description = "翻译器类型")
public enum TranslatorType {

    /**
     * 原始输出 - 不进行特殊后处理
     */
    RAW(0, "原始输出"),

    /**
     * YOLOv5 目标检测
     */
    YOLO_V5(1, "YOLOv5目标检测"),

    /**
     * YOLOv8 目标检测
     */
    YOLO_V8(2, "YOLOv8目标检测"),

    /**
     * YOLOv11 目标检测
     */
    YOLO_V11(4, "YOLOv11目标检测"),

    /**
     * 图像分类
     */
    CLASSIFICATION(3, "图像分类");

    /**
     * 类型值
     */
    @EnumValue
    @Schema(description = "类型值")
    private final Integer value;

    /**
     * 类型描述
     */
    @Schema(description = "类型描述")
    private final String desc;

    /**
     * 根据类型值获取枚举
     *
     * @param value 类型值
     * @return 枚举值
     */
    public static TranslatorType getByValue(Integer value) {
        if (value == null) {
            return RAW;
        }
        for (TranslatorType type : values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return RAW;
    }

    /**
     * 判断是否为检测类型
     */
    public boolean isDetection() {
        return this == YOLO_V5 || this == YOLO_V8 || this == YOLO_V11;
    }

    /**
     * 判断是否为分类类型
     */
    public boolean isClassification() {
        return this == CLASSIFICATION;
    }
}
