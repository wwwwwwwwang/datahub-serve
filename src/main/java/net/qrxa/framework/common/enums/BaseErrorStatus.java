package net.qrxa.framework.common.enums;

/**
 * 错误类型：错误类型由 2 位数字组成
 * 1) 00-09：预留数字；
 * 2) 10-49：系统类错误；
 * 3) 50-89：业务类错误；
 * 4) 90-99：预留数字。
 * 错误码：错误码由 3 为数字组成，从 000 开始，具体由各业务线定义。
 * 成功返回统一用 200 表示
 */
public interface BaseErrorStatus {

    /**
     * 获取编码
     *
     * @return 编码
     */
    Integer code();

    /**
     * 获取描述
     *
     * @return 描述
     */
    String desc();

}

