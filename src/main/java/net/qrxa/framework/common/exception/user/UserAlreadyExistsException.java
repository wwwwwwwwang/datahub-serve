package net.qrxa.framework.common.exception.user;

import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;

/**
 * 用户已存在异常
 * 当创建用户时，用户名、邮箱等唯一标识已存在于系统中时抛出此异常
 * 
 * @author qrxa
 * @date 2024/01/01
 */
public class UserAlreadyExistsException extends ServiceException {
    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     * 
     * @param message 异常信息
     */
    public UserAlreadyExistsException(String message) {
        super(ErrorCode.USERNAME_EXISTS.code(), message);
    }
    
    /**
     * 构造函数
     * 
     * @param value 冲突的值（用户名、邮箱等）
     * @param type 冲突的类型，如"用户名"、"邮箱"等
     */
    public UserAlreadyExistsException(String value, String type) {
        super(ErrorCode.USERNAME_EXISTS.code(), String.format("%s已存在: %s", type, value));
    }
} 