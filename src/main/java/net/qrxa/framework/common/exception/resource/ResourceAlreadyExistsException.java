package net.qrxa.framework.common.exception.resource;

import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;

/**
 * 资源已存在异常
 * 当创建资源时，资源的唯一标识已存在于系统中时抛出此异常
 * 
 * @author qrxa
 * @date 2024/01/01
 */
public class ResourceAlreadyExistsException extends ServiceException {
    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     * 
     * @param message 异常信息
     */
    public ResourceAlreadyExistsException(String message) {
        super(ErrorCode.DATA_ALREADY_EXISTS.code(), message);
    }
    
    /**
     * 构造函数
     * 
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     */
    public ResourceAlreadyExistsException(Object resourceId, String resourceType) {
        super(ErrorCode.DATA_ALREADY_EXISTS.code(), 
              String.format("%s已存在，ID: %s", resourceType, resourceId.toString()));
    }
    
    /**
     * 构造函数
     * 
     * @param resourceType 资源类型
     * @param criteria 标识条件描述
     * @param value 标识条件值
     */
    public ResourceAlreadyExistsException(String resourceType, String criteria, String value) {
        super(ErrorCode.DATA_ALREADY_EXISTS.code(), 
              String.format("%s已存在，%s: %s", resourceType, criteria, value));
    }
} 