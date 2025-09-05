package net.qrxa.framework.common.exception.user;

import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;

/**
 * 用户不存在异常
 * 当根据ID、用户名、邮箱等查找用户时，未找到相应用户的情况下抛出此异常
 * 
 * @author qrxa
 * @date 2024/01/01
 */
public class UserNotFoundException extends ServiceException {
    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     * 
     * @param message 异常信息
     */
    public UserNotFoundException(String message) {
        super(ErrorCode.USER_NOT_FIND.code(), message);
    }
    
    /**
     * 构造函数
     * 
     * @param userId 用户ID
     */
    public UserNotFoundException(Long userId) {
        super(ErrorCode.USER_NOT_FIND.code(), "用户不存在，ID: " + userId);
    }
    
    /**
     * 构造函数
     * 
     * @param username 用户名
     * @param type 标识类型，如"用户名"、"邮箱"等
     */
    public UserNotFoundException(String username, String type) {
        super(ErrorCode.USER_NOT_FIND.code(), String.format("用户不存在，%s: %s", type, username));
    }
} 