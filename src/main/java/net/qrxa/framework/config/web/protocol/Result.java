package net.qrxa.framework.config.web.protocol;

import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import net.qrxa.framework.common.enums.BaseErrorStatus;
import net.qrxa.framework.common.enums.ErrorCode;

import java.io.Serializable;
import java.util.Objects;

/**
 * 统一API返回结果封装类
 * 用于规范化接口响应格式，包含状态码、响应消息、业务数据和链路ID
 *
 * @author qrxa
 * @date 2024/03/21
 */
@Data
@Schema(name="统一返回结果", description = "API统一返回结果")
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 返回信息
     */
    @Schema(description = "返回消息", example = "操作成功")
    private String message = ErrorCode.SUCCESS.desc();

    /**
     * 返回状态码
     */
    @Schema(description = "返回状态码", example = "200表示成功，其他为错误码")
    private Integer code = ErrorCode.SUCCESS.code();

    /**
     * 返回数据
     * 注意：此处使用更详细的Schema注解，以确保在Knife4j文档中正确显示泛型类型的字段
     */
    @Schema(description = "业务数据", anyOf = Object.class, type = "object")
    private T data;

    /**
     * 链路ID
     */
    @Schema(description = "请求链路ID", example = "a1b2c3d4e5f6")
    private String traceId;

    /**
     * 默认构造函数
     */
    public Result() {
    }

    /**
     * 带参数的构造函数
     *
     * @param message 返回消息
     * @param code 返回状态码
     * @param data 返回数据
     */
    private Result(String message, Integer code, T data) {
        this.message = message;
        this.code = code;
        this.data = data;
    }

    /**
     * 构建返回结果
     *
     * @param message 返回消息
     * @param code 返回状态码
     * @param data 返回数据
     * @return Result对象
     */
    public static <T> Result<T> build(String message, Integer code, T data) {
        return new Result<>(message, code, data);
    }

    /**
     * 构建成功结果
     *
     * @param message 成功消息
     * @param data 返回数据
     * @return 成功的Result对象
     */
    public static <T> Result<T> buildSuccess(String message, T data) {
        if (StrUtil.isBlank(message)) {
            message = ErrorCode.SUCCESS.desc();
        }
        return build(message, ErrorCode.SUCCESS.code(), data);
    }

    /**
     * 构建成功结果（带消息）
     *
     * @param message 成功消息
     * @return 成功的Result对象
     */
    public static <T> Result<T> buildSuccess(String message) {
        return buildSuccess(message, null);
    }

    /**
     * 构建成功结果（默认消息）
     *
     * @return 成功的Result对象
     */
    public static <T> Result<T> buildSuccess() {
        return buildSuccess(ErrorCode.SUCCESS.desc(), null);
    }

    /**
     * 构建成功结果（带数据）
     *
     * @param data 返回数据
     * @return 成功的Result对象
     */
    public static <T> Result<T> buildSuccess(T data) {
        return buildSuccess(ErrorCode.SUCCESS.desc(), data);
    }

    /**
     * 构建失败结果（带状态码、消息和数据）
     *
     * @param code 错误状态码
     * @param message 错误消息
     * @param data 返回数据
     * @return 失败的Result对象
     */
    public static <T> Result<T> buildFailure(Integer code, String message, T data) {
        return build(message, code, data);
    }

    /**
     * 构建失败结果（带消息和数据）
     *
     * @param message 错误消息
     * @param data 返回数据
     * @return 失败的Result对象
     */
    public static <T> Result<T> buildFailure(String message, T data) {
        return build(message, ErrorCode.INTERNAL_SERVER_ERROR.code(), data);
    }

    /**
     * 构建默认失败结果
     *
     * @return 失败的Result对象
     */
    public static <T> Result<T> buildFailure() {
        return buildFailure(ErrorCode.INTERNAL_SERVER_ERROR.code(), ErrorCode.INTERNAL_SERVER_ERROR.desc());
    }

    /**
     * 构建失败结果（带消息）
     *
     * @param message 错误消息
     * @return 失败的Result对象
     */
    public static <T> Result<T> buildFailure(String message) {
        return buildFailure(message, null);
    }

    /**
     * 构建失败结果（带状态码和消息）
     *
     * @param code 错误状态码
     * @param message 错误消息
     * @return 失败的Result对象
     */
    public static <T> Result<T> buildFailure(Integer code, String message) {
        return build(message, code, null);
    }

    /**
     * 构建失败结果（基于错误状态枚举）
     *
     * @param errorCode 错误状态枚举
     * @return 失败的Result对象
     */
    public static <T> Result<T> buildFailure(BaseErrorStatus errorCode) {
        return buildFailure(errorCode.code(), errorCode.desc());
    }

    /**
     * 构建失败结果（基于错误状态枚举，带数据）
     *
     * @param errorCode 错误状态枚举
     * @param data 返回数据
     * @return 失败的Result对象
     */
    public static <T> Result<T> buildFailure(BaseErrorStatus errorCode, T data) {
        return buildFailure(errorCode.code(), errorCode.desc(), data);
    }

    /**
     * 构建失败结果（带数据）
     *
     * @param data 返回数据
     * @return 失败的Result对象
     */
    public static <T> Result<T> buildFailure(T data) {
        return buildFailure(ErrorCode.INTERNAL_SERVER_ERROR.desc(), data);
    }

    /**
     * 判断当前结果是否成功
     *
     * @return true表示成功，false表示失败
     */
    @Schema(description = "是否成功")
    public Boolean isSuccess() {
        return Objects.nonNull(this.code) && this.code.equals(ErrorCode.SUCCESS.code());
    }
}
