package net.qrxa.framework.common.constants;

import java.util.concurrent.TimeUnit;

/**
 * 缓存常量定义
 * 统一管理所有缓存相关的常量
 * <p>
 * 命名规范:
 * - 前缀: {模块}:{业务}:
 * - 过期时间: {业务}_EXPIRE_{单位}
 *
 * @author qrxa
 */
public class CacheConstants {

    // ==================== 缓存键前缀 ====================

    /**
     * 数据项导入缓存前缀
     */
    public static final String DATA_ITEM_IMPORT_PREFIX = "data_item:import:";

    /**
     * 验证码缓存前缀
     */
    public static final String VERIFY_CODE_PREFIX = "verify:code:";

    /**
     * 用户会话缓存前缀
     */
    public static final String USER_SESSION_PREFIX = "user:session:";

    /**
     * 用户信息缓存前缀
     */
    public static final String USER_INFO_PREFIX = "user:info:";

    /**
     * 权限缓存前缀
     */
    public static final String PERMISSION_PREFIX = "permission:";

    /**
     * 角色缓存前缀
     */
    public static final String ROLE_PREFIX = "role:";

    /**
     * 配置缓存前缀
     */
    public static final String CONFIG_PREFIX = "config:";

    /**
     * 字典缓存前缀
     */
    public static final String DICT_PREFIX = "dict:";

    /**
     * 分片上传任务缓存前缀
     */
    public static final String CHUNK_UPLOAD_PREFIX = "chunk:upload:";

    /**
     * 文件MD5到uploadId的映射前缀（用于断点续传）
     */
    public static final String CHUNK_FILE_MD5_PREFIX = "chunk:md5:";

    /**
     * 分片上传任务锁前缀（用于并发控制）
     */
    public static final String CHUNK_LOCK_PREFIX = "chunk:lock:";

    // ==================== 过期时间(分钟) ====================

    /**
     * 数据项导入缓存过期时间: 30分钟
     * 原因: 给用户足够时间预览和确认导入数据
     */
    public static final long DATA_ITEM_IMPORT_EXPIRE_MINUTES = 30;

    /**
     * 验证码过期时间: 5分钟
     * 原因: 安全考虑,验证码应该尽快失效
     */
    public static final long VERIFY_CODE_EXPIRE_MINUTES = 5;

    /**
     * 用户会话过期时间: 120分钟(2小时)
     * 原因: 平衡用户体验和安全性
     */
    public static final long USER_SESSION_EXPIRE_MINUTES = 120;

    /**
     * 用户信息缓存过期时间: 60分钟
     * 原因: 用户信息变更不频繁,可以缓存较长时间
     */
    public static final long USER_INFO_EXPIRE_MINUTES = 60;

    /**
     * 权限缓存过期时间: 30分钟
     * 原因: 权限变更需要及时生效,但也不能太频繁查询
     */
    public static final long PERMISSION_EXPIRE_MINUTES = 30;

    /**
     * 角色缓存过期时间: 30分钟
     */
    public static final long ROLE_EXPIRE_MINUTES = 30;

    /**
     * 配置缓存过期时间: 60分钟
     * 原因: 配置变更不频繁
     */
    public static final long CONFIG_EXPIRE_MINUTES = 60;

    /**
     * 字典缓存过期时间: 1440分钟(24小时)
     * 原因: 字典数据几乎不变,可以长期缓存
     */
    public static final long DICT_EXPIRE_MINUTES = 1440;

    // ==================== 过期时间(秒) ====================

    /**
     * 短信验证码过期时间: 300秒(5分钟)
     */
    public static final long SMS_CODE_EXPIRE_SECONDS = 300;

    /**
     * 图形验证码过期时间: 180秒(3分钟)
     */
    public static final long IMAGE_CODE_EXPIRE_SECONDS = 180;

    /**
     * 限流令牌过期时间: 60秒(1分钟)
     */
    public static final long RATE_LIMIT_EXPIRE_SECONDS = 60;

    // ==================== 过期时间(小时) ====================

    /**
     * 临时文件缓存过期时间: 24小时
     */
    public static final long TEMP_FILE_EXPIRE_HOURS = 24;

    /**
     * 分片上传任务过期时间: 24小时
     */
    public static final long CHUNK_UPLOAD_EXPIRE_HOURS = 24;

    /**
     * 报表数据缓存过期时间: 1小时
     */
    public static final long REPORT_DATA_EXPIRE_HOURS = 1;

    // ==================== 工具方法 ====================

    private CacheConstants() {
        // 工具类,禁止实例化
        throw new IllegalStateException("Utility class");
    }

    /**
     * 构建完整的缓存键
     *
     * @param prefix 前缀
     * @param keys   键值(可变参数)
     * @return 完整的缓存键
     */
    public static String buildKey(String prefix, Object... keys) {
        if (keys == null || keys.length == 0) {
            return prefix;
        }

        StringBuilder sb = new StringBuilder(prefix);
        for (Object key : keys) {
            if (key != null) {
                sb.append(key);
                sb.append(":");
            }
        }

        // 移除最后一个冒号
        if (sb.charAt(sb.length() - 1) == ':') {
            sb.setLength(sb.length() - 1);
        }

        return sb.toString();
    }

    /**
     * 转换为TimeUnit
     *
     * @param value 时间值
     * @param unit  时间单位
     * @return 转换后的时间和单位
     */
    public static class Expire {
        public final long value;
        public final TimeUnit unit;

        private Expire(long value, TimeUnit unit) {
            this.value = value;
            this.unit = unit;
        }

        public static Expire minutes(long value) {
            return new Expire(value, TimeUnit.MINUTES);
        }

        public static Expire seconds(long value) {
            return new Expire(value, TimeUnit.SECONDS);
        }

        public static Expire hours(long value) {
            return new Expire(value, TimeUnit.HOURS);
        }
    }
}

