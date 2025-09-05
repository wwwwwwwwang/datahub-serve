package net.qrxa.framework.common.utils;

import cn.hutool.core.util.IdUtil;

/**
 * 日志链路ID生成器
 */
public class TraceIdGenerator {
    
    /**
     * 生成链路ID
     * 使用UUID的前8位作为链路ID
     */
    public static String generateTraceId() {
        // 使用hutool的雪花算法生成链路ID
        return IdUtil.getSnowflake().nextIdStr();
    }
} 