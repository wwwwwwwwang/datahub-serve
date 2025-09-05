package net.qrxa.framework.common.exception.base;

import net.qrxa.framework.common.enums.BaseErrorStatus;
import net.qrxa.framework.common.enums.ErrorCode;
import lombok.Data;

/**
 * 基础异常
 */
@Data
public class ServiceException extends RuntimeException
{
    private static final long serialVersionUID = 1L;

    private Integer code;
    private Object  data;

    public ServiceException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public ServiceException(Integer code,String message) {
        super(message);
        this.code = code;
    }
    public ServiceException(Integer code,String message,Object  data) {
        super(message);
        this.code = code;
        this.data = data;
    }

    public ServiceException(String message) {
        super(message);
        setCode(ErrorCode.SERVICE_EXCEPTION.code());
    }
    public ServiceException(String message, Throwable cause) {
        super(message,cause);
        setCode(ErrorCode.SERVICE_EXCEPTION.code());
    }
    public ServiceException(BaseErrorStatus errorStatus) {
        super(errorStatus.desc());
        setCode(errorStatus.code());
    }
}
