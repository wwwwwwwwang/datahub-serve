package net.qrxa.framework.common.enums;

import lombok.Getter;

/**
 * 统一错误码枚举
 * 错误码分类：
 * - 系统级错误：10000-10999
 * - 权限相关错误：11000-11999
 * - 参数校验错误：12000-12999
 * - 业务逻辑错误：13000-13999
 * - 第三方服务错误：14000-14999
 * - 数据操作错误：15000-15999
 *
 * @author qrxa
 * @date 2024/03/21
 */
@Getter
public enum ErrorCode implements BaseErrorStatus {

    // ========== 成功状态码 ==========
    /**
     * 操作成功
     */
    SUCCESS(200, "操作成功"),

    // ========== 系统级错误 10000-10999 ==========
    /**
     * 系统内部错误
     */
    INTERNAL_SERVER_ERROR(10000, "系统异常,请稍后重试"),
    /**
     * 没有可用的服务器
     */
    NOT_HAVE_AVAILABLE_SERVER(10001, "没有可用的服务器"),
    /**
     * 不支持的方法
     */
    METHOD_NOT_ALLOWED(10002, "不支持的方法"),
    /**
     * 错误的请求方式
     */
    METHOD_REQUEST_ERROR(10003, "错误的请求方式"),
    /**
     * 请求的资源不存在
     */
    NOT_FOUND(10004, "请求的资源不存在"),
    /**
     * 请求过于频繁
     */
    TOO_MANY_REQUESTS(10005, "请求过于频繁"),
    /**
     * 数据冲突
     */
    CONFLICT(10006, "数据冲突"),

    // ========== 权限相关错误 11000-11999 ==========
    /**
     * 未登录或token已过期
     */
    UNAUTHORIZED(11000, "未登录或token已过期"),
    /**
     * 没有相关权限
     */
    FORBIDDEN(11001, "没有相关权限"),
    /**
     * 非法访问
     */
    ILLEGAL_ACCESS(11002, "非法访问,没有认证"),
    /**
     * 非法状态
     */
    ILLEGAL_STATE(11003, "非法状态"),
    /**
     * 无效令牌
     */
    INVALID_TOKEN(11004, "无效令牌"),
    /**
     * 无效的授权
     */
    INVALID_GRANT(11005, "无效的授权"),
    /**
     * 请求已失效
     */
    REQUEST_INVALID(11006, "请求已失效，请重新请求"),
    /**
     * IP错误
     */
    IP_ERROR(11007, "IP错误"),
    /**
     * 签名错误
     */
    SIGN_ERROR(11008, "签名错误"),
    /**
     * 重复请求
     */
    REPETITION_ERROR(11009, "重复请求"),

    // ========== 参数校验错误 12000-12999 ==========
    /**
     * 参数检验失败
     */
    VALIDATE_FAILED(12000, "参数检验失败"),
    /**
     * 参数错误
     */
    ILLEGAL_ARGUMENT(12001, "参数错误"),
    /**
     * 参数类型错误
     */
    ILLEGAL_ARGUMENT_TYPE(12002, "参数类型错误"),
    /**
     * 非法的数据格式
     */
    ILLEGAL_DATA(12003, "非法的数据格式"),
    /**
     * 数据重复
     */
    DUPLICATE_ERROR(12004, "数据重复"),
    /**
     * 缺少参数
     */
    MISSING_ARGUMENT(12005, "缺少参数"),
    /**
     * 验证码错误或已过期
     */
    INVALID_CODE_OR_EXPIRED(12006, "验证码错误或已过期"),
    /**
     * 验证码错误
     */
    INVALID_CODE_ERROR(12007, "验证码错误"),
    /**
     * 验证码已过期
     */
    INVALID_CODE_EXPIRED(12008, "验证码已过期"),
    /**
     * 验证码已失效
     */
    INVALID_CODE_INVALID(12009, "验证码已失效"),
    /**
     * 验证码校验失败（通用）
     */
    VERIFICATION_CODE_ERROR(12010, "验证码校验失败"),
    /**
     * 邮箱验证码错误
     */
    EMAIL_CODE_ERROR(12011, "邮箱验证码错误或已过期"),
    /**
     * 短信验证码错误
     */
    SMS_CODE_ERROR(12012, "短信验证码错误或已过期"),
    /**
     * 图形验证码错误
     */
    CAPTCHA_CODE_ERROR(12013, "图形验证码错误或已过期"),
    /**
     * 验证码参数提取失败
     */
    VERIFICATION_PARAM_ERROR(12014, "验证码参数提取失败"),
    /**
     * 验证码发送失败
     */
    VERIFICATION_SEND_ERROR(12015, "验证码发送失败"),
    /**
     * 验证码生成失败
     */
    VERIFICATION_GENERATE_ERROR(12016, "验证码生成失败"),

    // ========== 业务逻辑错误 13000-13999 ==========
    /**
     * 业务错误
     */
    SERVICE_EXCEPTION(13000, "业务错误"),
    /**
     * 信息不存在
     */
    INFO_NOT_EXSIST(13001, "信息不存在"),
    /**
     * 信息已存在
     */
    INFO_ALREADY_EXISTS(13002, "信息已存在"),
    /**
     * 无效验证码
     */
    INVALID_CODE(13003, "无效验证码"),
    /**
     * 操作失败
     */
    OPERATION_FAILURE(13004, "操作失败,请重试"),
    /**
     * 错误操作
     */
    OPERATION_MISTAKE(13005, "错误操作"),
    /**
     * 重复操作错误
     */
    REPETITION_OPERATION(13006, "重复操作错误"),
    /**
     * 用户不存在
     */
    USER_NOT_FIND(13007, "用户不存在"),
    /**
     * 用户被禁用或锁定
     */
    USER_DISABLED(13008, "用户被禁用或锁定"),
    /**
     * 账号或者密码错误
     */
    USER_PASSWORD_ERROR(13009, "账号或者密码错误"),
    /**
     * 用户名已存在
     */
    USERNAME_EXISTS(13010, "用户名已存在"),
    /**
     * 账号已被禁用
     */
    ACCOUNT_DISABLED(13011, "账号已被禁用"),
    /**
     * 原密码错误
     */
    OLD_PASSWORD_ERROR(13012, "原密码错误"),
    /**
     * 角色不存在
     */
    ROLE_NOT_FOUND(13013, "角色不存在"),
    /**
     * 角色编码已存在
     */
    ROLE_CODE_EXISTS(13014, "角色编码已存在"),
    /**
     * 角色下存在用户，无法删除
     */
    ROLE_HAS_USERS(13015, "角色下存在用户，无法删除"),
    /**
     * 超级管理员角色不能删除
     */
    ROLE_ADMIN_CANNOT_DELETE(13016, "超级管理员角色不能删除"),
    /**
     * 超级管理员角色不能修改
     */
    ROLE_ADMIN_CANNOT_UPDATE(13017, "超级管理员角色不能修改"),
    /**
     * 权限不存在
     */
    PERMISSION_NOT_FOUND(13018, "权限不存在"),
    /**
     * 权限编码已存在
     */
    PERMISSION_CODE_EXISTS(13019, "权限编码已存在"),
    /**
     * 存在子权限，无法删除
     */
    PERMISSION_HAS_CHILDREN(13020, "存在子权限，无法删除"),
    /**
     * 父级权限不存在
     */
    PERMISSION_PARENT_NOT_FOUND(13021, "父级权限不存在"),

    // ========== 第三方服务错误 14000-14999 ==========
    /**
     * 第三方api错误
     */
    THIRD_API_ERROR(14000, "第三方api错误"),
    /**
     * 发送短信错误
     */
    SMS_ERROE(14001, "发送短信错误"),
    /**
     * 上传文件错误
     */
    UPLOAD_ERROE(14002, "上传文件错误"),
    /**
     * 文件太大
     */
    MULTIPART_TOO_LARGE(14003, "文件超出最大限制"),
    /**
     * 邮箱不存在或无效
     */
    EMAIL_NOT_EXIST(14004, "收件人邮箱不存在或无效，请检查后重试"),

    // ========== 数据操作错误 15000-15999 ==========
    /**
     * 数据不存在
     */
    DATA_NOT_FOUND(15000, "数据不存在"),
    /**
     * 数据已存在
     */
    DATA_ALREADY_EXISTS(15001, "数据已存在"),
    /**
     * 数据操作失败
     */
    DATA_OPERATION_FAILED(15002, "数据操作失败");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 提示信息
     */
    private final String desc;

    ErrorCode(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public Integer code() {
        return this.code;
    }

    @Override
    public String desc() {
        return this.desc;
    }
} 