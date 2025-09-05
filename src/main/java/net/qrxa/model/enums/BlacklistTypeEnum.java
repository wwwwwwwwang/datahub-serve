package net.qrxa.model.enums;

/**
 * 黑名单类型枚举
 * 用于标识黑名单记录的类型
 *
 * @author qrxa
 * @date 2024/01/01
 */
public enum BlacklistTypeEnum {
    /** 邮箱黑名单 */
    EMAIL("EMAIL", "邮箱黑名单"),
    /** 域名黑名单 */
    DOMAIN("DOMAIN", "域名黑名单"),
    /** IP黑名单 */
    IP("IP", "IP黑名单");

    private final String code;
    private final String desc;

    BlacklistTypeEnum(String code, String desc) {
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
     * @param code 类型代码
     * @return 枚举值
     */
    public static BlacklistTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (BlacklistTypeEnum type : values()) {
            if (type.getCode().equalsIgnoreCase(code)) {
                return type;
            }
        }
        return null;
    }
} 