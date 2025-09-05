package net.qrxa.framework.common.exception.operation;

import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;

/**
 * 操作失败异常
 * 当业务操作执行过程中发生失败时抛出此异常
 * 
 * @author qrxa
 * @date 2024/01/01
 */
public class OperationFailedException extends ServiceException {
    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     * 
     * @param message 异常信息
     */
    public OperationFailedException(String message) {
        super(ErrorCode.OPERATION_FAILURE.code(), message);
    }
    
    /**
     * 构造函数
     * 
     * @param operation 操作名称
     * @param isOperation 是否为操作名称，用于区分重载
     */
    public OperationFailedException(String operation, boolean isOperation) {
        super(ErrorCode.OPERATION_FAILURE.code(), 
              String.format("操作[%s]执行失败，请稍后重试", operation));
    }
    
    /**
     * 构造函数
     * 
     * @param operation 操作名称
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     */
    public OperationFailedException(String operation, String resourceType, Object resourceId) {
        super(ErrorCode.OPERATION_FAILURE.code(), 
              String.format("对%s[%s]执行操作[%s]失败，请稍后重试", 
                            resourceType, resourceId.toString(), operation));
    }
    
    /**
     * 构造函数
     * 
     * @param operation 操作名称
     * @param reason 失败原因
     * @param cause 原始异常
     */
    public OperationFailedException(String operation, String reason, Throwable cause) {
        super(ErrorCode.OPERATION_FAILURE.code(), 
              String.format("操作[%s]执行失败，原因：%s", operation, reason), cause);
    }
} 