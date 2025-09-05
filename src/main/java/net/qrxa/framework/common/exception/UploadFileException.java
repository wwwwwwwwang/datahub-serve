package net.qrxa.framework.common.exception;

/**
 * 自定义上传文件异常类
 * 继承自ServiceException，用于处理文件上传过程中发生的错误
 */
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.base.ServiceException;

public class UploadFileException extends ServiceException {

    // 序列化ID，用于反序列化过程中的版本控制
    private static final long serialVersionUID = -128173878805641943L;

    /**
     * 构造函数，根据错误信息初始化异常对象
     * @param message 错误信息，描述上传文件时发生的错误
     */
    public UploadFileException(String message){
        // 调用父类构造函数，使用通用错误状态码和错误信息初始化
        super(ErrorCode.UPLOAD_ERROE.code(),message);
    }

    /**
     * 构造函数，根据错误信息和原始异常初始化异常对象
     * @param message 错误信息，描述上传文件时发生的错误
     * @param cause 原始异常，导致当前异常的底层原因
     */
    public UploadFileException(String message, Throwable cause){
        // 调用父类构造函数，使用通用错误状态码、错误信息和原始异常初始化
        super(ErrorCode.UPLOAD_ERROE.code(), message, cause);
    }

    /**
     * 构造函数，根据错误代码、错误信息和原始异常初始化异常对象
     * @param code 错误代码，表示具体的错误类型
     * @param message 错误信息，描述上传文件时发生的错误
     * @param cause 原始异常，导致当前异常的底层原因
     */
    public UploadFileException(Integer code, String message, Throwable cause) {
        // 调用父类构造函数，使用错误代码、错误信息和原始异常初始化
        super(code,message, cause);
    }

    /**
     * 构造函数，根据错误代码和错误信息初始化异常对象
     * @param code 错误代码，表示具体的错误类型
     * @param message 错误信息，描述上传文件时发生的错误
     */
    public UploadFileException(Integer code, String message) {
        // 调用父类构造函数，使用错误代码和错误信息初始化
        super(code,message);
    }

}
