package net.qrxa.framework.common.exception;

import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;

/**
 * @ClassName: ServiceIllegalStateException
 * @desc 非法状态异常
 **/
public class ServiceIllegalStateException extends ServiceException {
    private static final long serialVersionUID = -128173878805641943L;

    public ServiceIllegalStateException(String message){
        super(ErrorCode.ILLEGAL_STATE.code(),message);
    }
    public ServiceIllegalStateException(Integer code, String message, Throwable cause) {
        super(code,message, cause);
    }

    public ServiceIllegalStateException(Integer code, String message) {
        super(code,message);
    }

}
