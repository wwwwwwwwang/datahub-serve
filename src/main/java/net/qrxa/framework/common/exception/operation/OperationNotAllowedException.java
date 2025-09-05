package net.qrxa.framework.common.exception.operation;

import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;

/**
 * 操作不允许异常
 * 当用户尝试执行在当前状态下不允许的操作时抛出此异常
 * 
 * @author qrxa
 * @date 2024/01/01
 */
public class OperationNotAllowedException extends ServiceException {
    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     * 
     * @param message 异常信息
     */
    public OperationNotAllowedException(String message) {
        super(ErrorCode.OPERATION_MISTAKE.code(), message);
    }
    
    /**
     * 构造函数
     * 
     * @param operation 操作名称
     * @param reason 不允许原因
     */
    public OperationNotAllowedException(String operation, String reason) {
        super(ErrorCode.OPERATION_MISTAKE.code(), 
              String.format("不允许执行操作[%s]，原因：%s", operation, reason));
    }
    
    /**
     * 构造函数
     * 
     * @param operation 操作名称
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param reason 不允许原因
     */
    public OperationNotAllowedException(String operation, String resourceType, 
                                        Object resourceId, String reason) {
        super(ErrorCode.OPERATION_MISTAKE.code(), 
              String.format("不允许对%s[%s]执行操作[%s]，原因：%s", 
                           resourceType, resourceId.toString(), operation, reason));
    }
} 