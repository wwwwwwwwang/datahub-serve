package net.qrxa.model.enums;

/**
 * 黑名单操作类型枚举
 * 用于标识黑名单的操作类型
 *
 * @author qrxa
 * @date 2024/01/01
 */
public enum BlacklistOperationEnum {
    /** 添加黑名单 */
    ADD("ADD", "添加黑名单"),
    /** 移除黑名单 */
    REMOVE("REMOVE", "移除黑名单");

    private final String code;
    private final String desc;

    BlacklistOperationEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取枚举值
     *
     * @param code 操作类型代码
     * @return 枚举值
     */
    public static BlacklistOperationEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (BlacklistOperationEnum operation : values()) {
            if (operation.getCode().equalsIgnoreCase(code)) {
                return operation;
            }
        }
        return null;
    }
} 