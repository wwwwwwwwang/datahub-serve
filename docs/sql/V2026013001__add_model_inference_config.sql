-- ============================================================
-- DJL 推理模块数据库迁移脚本
-- 文件: V2026013001__add_model_inference_config.sql
-- 描述: 为 sys_model 表添加推理配置字段
-- 作者: wangjian
-- 日期: 2026-01-30
-- 兼容: MySQL 8.x
-- ============================================================

-- 使用存储过程来安全添加列（如果不存在）
DELIMITER //

DROP PROCEDURE IF EXISTS add_column_if_not_exists //

CREATE PROCEDURE add_column_if_not_exists()
BEGIN
    -- 添加 translator_type 字段
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_schema = DATABASE() 
        AND table_name = 'sys_model' 
        AND column_name = 'translator_type'
    ) THEN
        ALTER TABLE sys_model ADD COLUMN translator_type TINYINT DEFAULT 0 
            COMMENT '翻译器类型: 0-RAW, 1-YOLO_V5, 2-YOLO_V8, 3-CLASSIFICATION';
    END IF;

    -- 添加 input_width 字段
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_schema = DATABASE() 
        AND table_name = 'sys_model' 
        AND column_name = 'input_width'
    ) THEN
        ALTER TABLE sys_model ADD COLUMN input_width INT DEFAULT NULL 
            COMMENT '模型输入宽度';
    END IF;

    -- 添加 input_height 字段
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_schema = DATABASE() 
        AND table_name = 'sys_model' 
        AND column_name = 'input_height'
    ) THEN
        ALTER TABLE sys_model ADD COLUMN input_height INT DEFAULT NULL 
            COMMENT '模型输入高度';
    END IF;

    -- 添加 input_mean 字段
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_schema = DATABASE() 
        AND table_name = 'sys_model' 
        AND column_name = 'input_mean'
    ) THEN
        ALTER TABLE sys_model ADD COLUMN input_mean VARCHAR(100) DEFAULT NULL 
            COMMENT '归一化均值JSON, 如: [0.485, 0.456, 0.406]';
    END IF;

    -- 添加 input_std 字段
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_schema = DATABASE() 
        AND table_name = 'sys_model' 
        AND column_name = 'input_std'
    ) THEN
        ALTER TABLE sys_model ADD COLUMN input_std VARCHAR(100) DEFAULT NULL 
            COMMENT '归一化标准差JSON, 如: [0.229, 0.224, 0.225]';
    END IF;

    -- 添加 conf_threshold 字段
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_schema = DATABASE() 
        AND table_name = 'sys_model' 
        AND column_name = 'conf_threshold'
    ) THEN
        ALTER TABLE sys_model ADD COLUMN conf_threshold FLOAT DEFAULT NULL 
            COMMENT '置信度阈值';
    END IF;

    -- 添加 nms_threshold 字段
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_schema = DATABASE() 
        AND table_name = 'sys_model' 
        AND column_name = 'nms_threshold'
    ) THEN
        ALTER TABLE sys_model ADD COLUMN nms_threshold FLOAT DEFAULT NULL 
            COMMENT 'NMS阈值';
    END IF;

    -- 添加 class_labels 字段
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_schema = DATABASE() 
        AND table_name = 'sys_model' 
        AND column_name = 'class_labels'
    ) THEN
        ALTER TABLE sys_model ADD COLUMN class_labels TEXT DEFAULT NULL 
            COMMENT '类别标签JSON, 如: ["健康", "病害"]';
    END IF;
END //

DELIMITER ;

-- 执行存储过程
CALL add_column_if_not_exists();

-- 清理存储过程
DROP PROCEDURE IF EXISTS add_column_if_not_exists;

-- 验证添加的字段
SELECT COLUMN_NAME, COLUMN_TYPE, COLUMN_COMMENT 
FROM information_schema.columns 
WHERE table_schema = DATABASE() 
AND table_name = 'sys_model' 
AND column_name IN ('translator_type', 'input_width', 'input_height', 
                    'input_mean', 'input_std', 'conf_threshold', 
                    'nms_threshold', 'class_labels')
ORDER BY ORDINAL_POSITION;
