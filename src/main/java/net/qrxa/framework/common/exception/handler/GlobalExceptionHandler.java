package net.qrxa.framework.common.exception.handler;

import cn.hutool.core.util.StrUtil;
import net.qrxa.framework.common.filter.TraceIdFilter;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.ServiceIllegalArgumentException;
import net.qrxa.framework.common.exception.ServiceIllegalStateException;
import net.qrxa.framework.common.exception.UploadFileException;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.config.web.protocol.Result;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.concurrent.TimeoutException;

/**
 * 全局异常处理器
 * 统一处理系统异常和业务异常
 * 转换为标准响应格式
 * 
 * @date 2024/01/01
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler implements ResponseBodyAdvice<Object> {

    // ========== 自定义业务异常处理 ==========

    /**
     * 处理业务异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex ServiceException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(ServiceException.class)
    @ResponseStatus(HttpStatus.OK)  // 业务异常返回200状态码
    public Result<?> baseExceptionHandler(ServiceException ex) {
        log.error("业务异常 [{}]: {}", ex.getCode(), ex.getMessage(), ex);
        return Result.buildFailure(ex.getCode(), ex.getMessage(), ex.getData());
    }

    /**
     * 处理非法参数业务异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex ServiceIllegalArgumentException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(ServiceIllegalArgumentException.class)
    @ResponseStatus(HttpStatus.OK)  // 业务异常返回200状态码
    public Result<?> serviceIllegalArgumentExceptionHandler(ServiceIllegalArgumentException ex) {
        log.error("业务参数异常 [{}]: {}", ex.getCode(), ex.getMessage(), ex);
        return Result.buildFailure(ex.getCode(), ex.getMessage(), ex.getData());
    }

    /**
     * 处理非法状态业务异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex ServiceIllegalStateException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(ServiceIllegalStateException.class)
    @ResponseStatus(HttpStatus.OK)  // 业务异常返回200状态码
    public Result<?> serviceIllegalStateExceptionHandler(ServiceIllegalStateException ex) {
        log.error("业务状态异常 [{}]: {}", ex.getCode(), ex.getMessage(), ex);
        return Result.buildFailure(ex.getCode(), ex.getMessage(), ex.getData());
    }

    /**
     * 处理文件上传异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex UploadFileException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(UploadFileException.class)
    @ResponseStatus(HttpStatus.OK)  // 业务异常返回200状态码
    public Result<?> uploadFileExceptionHandler(UploadFileException ex) {
        log.error("文件上传异常 [{}]: {}", ex.getCode(), ex.getMessage(), ex);
        return Result.buildFailure(ex.getCode(), ex.getMessage(), ex.getData());
    }

    // ========== 数据库相关异常处理 ==========

    /**
     * 处理数据库唯一约束异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex DuplicateKeyException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.OK)  // 业务异常返回200状态码
    public Result<?> duplicateKeyExceptionHandler(DuplicateKeyException ex) {
        log.error("数据库唯一性约束异常: {}", ex.getMessage(), ex);
        Throwable throwable = ex.getCause();
        if (throwable instanceof SQLIntegrityConstraintViolationException) {
            String errorMsg = throwable.getMessage();
            String parsedField = parse(errorMsg);
            if (StrUtil.isNotBlank(parsedField)) {
                return Result.buildFailure(ErrorCode.DUPLICATE_ERROR.code(), parsedField + " 已经存在");
            } else {
                // 无法解析具体字段时，返回原始错误信息
                return Result.buildFailure(ErrorCode.DUPLICATE_ERROR.code(), "数据已存在: " + errorMsg);
            }
        }
        return Result.buildFailure(ErrorCode.DUPLICATE_ERROR);
    }

    /**
     * 处理数据完整性违反异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex DataIntegrityViolationException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> dataIntegrityViolationExceptionHandler(DataIntegrityViolationException ex) {
        log.error("数据完整性违反异常: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.DATA_OPERATION_FAILED.code(), "数据操作违反完整性约束");
    }

    /**
     * 处理数据访问异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex DataAccessException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> dataAccessExceptionHandler(DataAccessException ex) {
        log.error("数据访问异常: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.DATA_OPERATION_FAILED.code(), "数据访问失败，请稍后重试");
    }

    /**
     * 处理SQL异常
     * 返回HTTP 500状态码 + 系统错误信息
     * @param ex SQLException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(SQLException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> sqlExceptionHandler(SQLException ex) {
        log.error("SQL异常: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.INTERNAL_SERVER_ERROR.code(), "数据库操作异常，请联系管理员");
    }

    // ========== 参数校验相关异常处理 ==========

    /**
     * 处理参数校验异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex MethodArgumentNotValidException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)  // 业务异常返回200状态码
    public Result<?> validationErrorHandler(MethodArgumentNotValidException ex) {
        log.error("参数验证异常: {}", ex.getMessage(), ex);
        BindingResult result = ex.getBindingResult();
        final List<FieldError> fieldErrors = result.getFieldErrors();
        StringBuilder builder = new StringBuilder();
        for (FieldError error : fieldErrors) {
            builder.append(error.getDefaultMessage()).append("\n");
        }
        return Result.buildFailure(ErrorCode.ILLEGAL_ARGUMENT.code(), builder.toString());
    }

    /**
     * 处理表单绑定异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex BindException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> bindExceptionHandler(BindException ex) {
        log.error("表单绑定异常: {}", ex.getMessage(), ex);
        StringBuilder builder = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            builder.append(error.getDefaultMessage()).append("\n")
        );
        return Result.buildFailure(ErrorCode.ILLEGAL_ARGUMENT.code(), builder.toString());
    }

    /**
     * 处理请求参数缺失异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex MissingServletRequestParameterException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> missingServletRequestParameterExceptionHandler(MissingServletRequestParameterException ex) {
        log.error("请求参数缺失: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.MISSING_ARGUMENT.code(), "缺少必要的请求参数: " + ex.getParameterName());
    }

    /**
     * 处理JSON解析异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex HttpMessageNotReadableException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> httpMessageNotReadableExceptionHandler(HttpMessageNotReadableException ex) {
        log.error("JSON解析异常: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.ILLEGAL_DATA.code(), "请求数据格式不正确，请检查JSON格式");
    }

    /**
     * 处理断言异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex IllegalArgumentException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.OK)  // 业务异常返回200状态码
    public Result<?> illegalArgumentExceptionHandler(IllegalArgumentException ex) {
        log.error("参数异常: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.ILLEGAL_ARGUMENT.code(), ex.getMessage());
    }

    // ========== 安全相关异常处理 ==========

    /**
     * 处理身份认证异常
     * 返回HTTP 401状态码 + 业务错误码
     * @param ex AuthenticationException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<?> authenticationExceptionHandler(AuthenticationException ex) {
        log.error("身份认证异常: {}", ex.getMessage(), ex);
        String message = "认证失败";
        
        if (ex instanceof BadCredentialsException) {
            message = "用户名或密码错误";
        } else if (ex instanceof InsufficientAuthenticationException) {
            message = "请先进行身份认证";
        }else if (ex instanceof InternalAuthenticationServiceException) {
            message = "账号已被禁用";
        } else if (ex instanceof AuthenticationCredentialsNotFoundException) {
            message = "未找到认证凭据";
        }
        
        return Result.buildFailure(ErrorCode.UNAUTHORIZED.code(), message);
    }

    /**
     * 处理权限不足异常
     * 返回HTTP 403状态码 + 业务错误码
     * @param ex AccessDeniedException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<?> accessDeniedExceptionHandler(AccessDeniedException ex) {
        log.error("权限不足异常: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.FORBIDDEN.code(), "您没有权限执行此操作");
    }

    // ========== 请求相关异常处理 ==========

    /**
     * 处理HTTP请求方法不支持异常
     * 返回HTTP 405状态码 + 错误信息
     * @param ex HttpRequestMethodNotSupportedException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)  // 方法不允许返回405状态码
    public Result<?> httpRequestMethodNotSupportedExceptionHandler(HttpRequestMethodNotSupportedException ex) {
        log.error("请求方法不支持: {}", ex.getMessage(), ex);
        return Result.buildFailure(HttpStatus.METHOD_NOT_ALLOWED.value(), "不支持的请求方法: " + ex.getMethod());
    }

    /**
     * 处理资源未找到异常
     * 返回HTTP 404状态码 + 业务错误码
     * @param ex NoHandlerFoundException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<?> noHandlerFoundExceptionHandler(NoHandlerFoundException ex) {
        log.error("请求资源不存在: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.NOT_FOUND.code(), "请求的资源不存在: " + ex.getRequestURL());
    }

    /**
     * 处理媒体类型不支持异常
     * 返回HTTP 415状态码 + 业务错误码
     * @param ex HttpMediaTypeNotSupportedException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public Result<?> httpMediaTypeNotSupportedExceptionHandler(HttpMediaTypeNotSupportedException ex) {
        log.error("不支持的媒体类型: {}", ex.getMessage(), ex);
        return Result.buildFailure(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(), "不支持的媒体类型: " + ex.getContentType());
    }

    // ========== 文件上传相关异常处理 ==========

    /**
     * 处理文件上传大小超限异常
     * 返回HTTP 200状态码 + 业务错误码
     * @param ex MaxUploadSizeExceededException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<?> maxUploadSizeExceededExceptionHandler(MaxUploadSizeExceededException ex) {
        log.error("文件上传大小超限: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.MULTIPART_TOO_LARGE.code(), "上传文件大小超过限制");
    }

    // ========== I/O相关异常处理 ==========

    /**
     * 处理I/O异常
     * 返回HTTP 500状态码 + 系统错误信息
     * @param ex IOException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(IOException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> ioExceptionHandler(IOException ex) {
        log.error("I/O异常: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.INTERNAL_SERVER_ERROR.code(), "I/O操作失败，请稍后重试");
    }

    /**
     * 处理超时异常
     * 返回HTTP 500状态码 + 系统错误信息
     * @param ex TimeoutException异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(TimeoutException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> timeoutExceptionHandler(TimeoutException ex) {
        log.error("操作超时: {}", ex.getMessage(), ex);
        return Result.buildFailure(ErrorCode.INTERNAL_SERVER_ERROR.code(), "操作超时，请稍后重试");
    }

    // ========== 通用异常处理 ==========

    /**
     * 处理未捕获的系统异常
     * 返回HTTP 500状态码 + 通用错误信息
     * @param ex Exception异常
     * @return 包含错误码和错误信息的Result对象
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)  // 系统异常返回500状态码
    public Result<?> otherExceptionHandler(Exception ex) {
        log.error("系统异常: {}", ex.getMessage(), ex);
        return Result.buildFailure(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统异常，请稍后重试");
    }

    // ========== 工具方法 ==========

    /**
     * 解析SQL唯一约束异常消息，提取重复的字段值
     * 
     * @param msg SQL异常消息
     * @return 解析出的字段值，如果解析失败则返回空字符串
     */
    private String parse(String msg) {
        // 空值检查
        if (StrUtil.isBlank(msg)) {
            log.warn("尝试解析空的SQL异常消息");
            return "";
        }

        String indexOfStr = "Duplicate entry '";
        String endStr = "' for key";
        String result = "";

        try {
            // 检查消息格式是否符合预期
            int startIndex = msg.indexOf(indexOfStr);
            int endIndex = msg.indexOf(endStr);
            
            if (startIndex >= 0 && endIndex > startIndex) {
                // 提取重复值
                result = msg.substring(startIndex + indexOfStr.length(), endIndex);
                log.debug("成功从SQL异常消息中解析出重复值: {}", result);
            } else {
                // 消息格式不符合预期
                log.warn("SQL异常消息格式不符合预期，无法解析: {}", msg);
            }
        } catch (Exception e) {
            // 记录解析异常，但不影响主流程
            log.warn("解析SQL异常消息时出错: {}", msg, e);
        }
        
        return result;
    }

    // ========== ResponseBodyAdvice实现 ==========

    /**
     * 是否支持响应体转换
     */
    @Override
    public boolean supports(MethodParameter returnType, Class converterType) {
        return true;
    }

    /**
     * 响应体写出前处理，添加链路ID
     */
    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType, 
                                  Class selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {
        if(body instanceof Result){
            Result<?> result = (Result<?>) body;
            result.setTraceId(MDC.get(TraceIdFilter.TRACE_ID));
        }
        return body;
    }
}