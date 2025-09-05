package net.qrxa.framework.common.exception.resource;

import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;

/**
 * 资源不存在异常
 * 当请求的资源不存在时抛出此异常，可用于文件、配置、数据记录等各类资源
 * 
 * @author qrxa
 * @date 2024/01/01
 */
public class ResourceNotFoundException extends ServiceException {
    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     * 
     * @param message 异常信息
     */
    public ResourceNotFoundException(String message) {
        super(ErrorCode.DATA_NOT_FOUND.code(), message);
    }
    
    /**
     * 构造函数
     * 
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     */
    public ResourceNotFoundException(Object resourceId, String resourceType) {
        super(ErrorCode.DATA_NOT_FOUND.code(), 
              String.format("%s不存在，ID: %s", resourceType, resourceId.toString()));
    }
    
    /**
     * 构造函数
     * 
     * @param resourceType 资源类型
     * @param criteria 查询条件描述
     * @param value 查询条件值
     */
    public ResourceNotFoundException(String resourceType, String criteria, String value) {
        super(ErrorCode.DATA_NOT_FOUND.code(), 
              String.format("%s不存在，%s: %s", resourceType, criteria, value));
    }
} 