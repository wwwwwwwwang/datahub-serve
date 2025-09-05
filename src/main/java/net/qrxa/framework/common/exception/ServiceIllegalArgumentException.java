package net.qrxa.framework.common.exception;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.enums.ErrorCode;

/**
 * @ClassName: ServiceIllegalArgumentException
 * @desc 非法参数异常
 **/
public class ServiceIllegalArgumentException extends ServiceException {
    private static final long serialVersionUID = -128173878805641943L;

    public ServiceIllegalArgumentException(String message){
        super(ErrorCode.ILLEGAL_ARGUMENT.code(),message);
    }
    public ServiceIllegalArgumentException(Integer code, String message, Throwable cause) {
        super(code,message, cause);
    }

    public ServiceIllegalArgumentException(Integer code, String message) {
        super(code,message);
    }

}
