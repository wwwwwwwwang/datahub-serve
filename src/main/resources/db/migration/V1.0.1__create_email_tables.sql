-- 邮件发送限制配置表
CREATE TABLE `sys_email_limit` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `max_per_day` int(11) NOT NULL DEFAULT 10 COMMENT '每日最大发送次数',
    `max_per_hour` int(11) NOT NULL DEFAULT 5 COMMENT '每小时最大发送次数',
    `min_interval` int(11) NOT NULL DEFAULT 60 COMMENT '最小发送间隔(秒)',
    `enable_auto_block` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否启用自动封禁',
    `failure_threshold` int(11) NOT NULL DEFAULT 5 COMMENT '自动封禁失败阈值',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮件发送限制配置';

-- 邮件黑名单表
CREATE TABLE `sys_email_blacklist` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `type` varchar(20) NOT NULL COMMENT '黑名单类型(EMAIL/DOMAIN/IP)',
    `value` varchar(255) NOT NULL COMMENT '黑名单值',
    `reason` varchar(255) DEFAULT NULL COMMENT '加入黑名单原因',
    `block_time` datetime NOT NULL COMMENT '封禁时间',
    `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_type_value` (`type`, `value`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮件黑名单';

-- 邮件发送记录表
CREATE TABLE `sys_email_record` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `email` varchar(255) NOT NULL COMMENT '收件人邮箱',
    `subject` varchar(255) NOT NULL COMMENT '邮件主题',
    `content` text NOT NULL COMMENT '邮件内容',
    `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '发送状态(0:失败,1:成功)',
    `error_msg` varchar(255) DEFAULT NULL COMMENT '错误信息',
    `ip` varchar(64) DEFAULT NULL COMMENT '发送者IP',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
    `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
    `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
    PRIMARY KEY (`id`),
    KEY `idx_email_time` (`email`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮件发送记录';

-- 插入默认配置
INSERT INTO `sys_email_limit` (`max_per_day`, `max_per_hour`, `min_interval`, `enable_auto_block`, `failure_threshold`) 
VALUES (10, 5, 60, 0, 5); 