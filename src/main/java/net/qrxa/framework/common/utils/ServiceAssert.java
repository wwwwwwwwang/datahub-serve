package net.qrxa.framework.common.utils;

import cn.hutool.core.util.StrUtil;
import net.qrxa.framework.common.enums.BaseErrorStatus;
import net.qrxa.framework.common.exception.ServiceIllegalArgumentException;
import net.qrxa.framework.common.exception.ServiceIllegalStateException;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.exception.operation.OperationFailedException;
import net.qrxa.framework.common.exception.operation.OperationNotAllowedException;
import net.qrxa.framework.common.exception.resource.ResourceAlreadyExistsException;
import net.qrxa.framework.common.exception.resource.ResourceNotFoundException;
import net.qrxa.framework.common.exception.user.UserAlreadyExistsException;
import net.qrxa.framework.common.exception.user.UserNotFoundException;
import org.springframework.lang.Nullable;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * 业务断言工具类
 * 用于校验业务参数，抛出业务异常
 * 此工具类提供了一系列静态方法，用于在业务逻辑中进行参数校验和状态检查
 * 当校验失败时，会抛出相应的业务异常
 *
 * @date 2024/01/01
 */
public abstract class ServiceAssert {

    // ==================== 基础断言方法 ====================

    /**
     * 断言一个布尔表达式，如果表达式为false则抛出ServiceIllegalStateException异常
     * 此方法主要用于检查对象的状态是否符合预期
     * 
     * @param expression 需要检查的布尔表达式
     * @param message 断言失败时的错误信息
     * @throws ServiceIllegalStateException 如果表达式为false则抛出此异常
     */
    public static void state(boolean expression, String message) {
        if (!expression) {
            throw new ServiceIllegalStateException(message);
        }
    }

    /**
     * 根据给定的布尔表达式判断，若表达式为假，则抛出指定的服务异常
     * 用于在业务逻辑中进行状态检查，支持自定义错误状态
     *
     * @param expression 布尔表达式，表示需要验证的条件
     * @param errorStatus 错误状态枚举，用于指定异常的具体错误信息
     * @throws ServiceException 如果表达式为假，抛出包含指定错误状态的异常
     */
    public static void state(boolean expression, BaseErrorStatus errorStatus) {
        if (!expression) {
            throw new ServiceException(errorStatus);
        }
    }

    /**
     * 根据给定的条件抛出服务异常
     * 用于简化条件判断和异常抛出的代码
     *
     * @param message 异常信息
     * @param expression 条件表达式
     * @throws ServiceException 当条件为false时抛出此异常
     */
    public static void state(String message, boolean expression) {
        if (!expression) {
            throw new ServiceException(message);
        }
    }

    /**
     * 校验给定的布尔表达式，并在表达式为假时抛出带有指定错误代码的异常
     * 
     * @param expression 要校验的布尔表达式
     * @param code 错误代码
     * @param message 错误信息
     * @throws ServiceException 当表达式为假时抛出的异常
     */
    public static void state(boolean expression, Integer code, String message) {
        if (!expression) {
            throw new ServiceException(code, message);
        }
    }

    /**
     * 使用消息提供者函数检查状态
     * 这个方法允许延迟构造错误消息，只有在需要时才会创建消息字符串
     *
     * @param expression 要检查的布尔表达式
     * @param messageSupplier 提供错误消息的函数
     * @throws ServiceIllegalStateException 当表达式为假时抛出此异常
     */
    public static void state(boolean expression, Supplier<String> messageSupplier) {
        if (!expression) {
            throw new ServiceIllegalStateException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证给定的表达式是否为false
     * 主要用于参数验证，如果表达式为true则抛出参数非法异常
     *
     * @param expression 要验证的布尔表达式
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当表达式为true时抛出此异常
     */
    public static void isFalse(boolean expression, String message) {
        if (expression) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 验证给定的表达式是否为true
     * 主要用于参数验证，如果表达式为false则抛出参数非法异常
     *
     * @param expression 要验证的布尔表达式
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当表达式为false时抛出此异常
     */
    public static void isTrue(boolean expression, String message) {
        if (!expression) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证表达式是否为true
     * 
     * @param expression 要验证的布尔表达式
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当表达式为false时抛出此异常
     */
    public static void isTrue(boolean expression, Supplier<String> messageSupplier) {
        if (!expression) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证对象是否为null
     * 如果对象不为null则抛出异常
     *
     * @param object 要检查的对象
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当对象不为null时抛出此异常
     */
    public static void isNull(@Nullable Object object, String message) {
        if (Objects.nonNull(object)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证对象是否为null
     *
     * @param object 要检查的对象
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当对象不为null时抛出此异常
     */
    public static void isNull(@Nullable Object object, Supplier<String> messageSupplier) {
        if (Objects.nonNull(object)) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证对象不为null
     * 常用于参数校验
     *
     * @param object 要检查的对象
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当对象为null时抛出此异常
     */
    public static void notNull(@Nullable Object object, String message) {
        if (Objects.isNull(object)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证对象不为null
     *
     * @param object 要检查的对象
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当对象为null时抛出此异常
     */
    public static void notNull(@Nullable Object object, Supplier<String> messageSupplier) {
        if (Objects.isNull(object)) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证字符串不为空
     * 检查字符串既不为null也不为空字符串
     *
     * @param text 要检查的字符串
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当字符串为空时抛出此异常
     */
    public static void hasLength(@Nullable String text, String message) {
        if (!StringUtils.hasLength(text)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证字符串不为空
     *
     * @param text 要检查的字符串
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当字符串为空时抛出此异常
     */
    public static void hasLength(@Nullable String text, Supplier<String> messageSupplier) {
        if (!StringUtils.hasLength(text)) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证字符串是否包含实际内容
     * 检查字符串不为null且至少包含一个非空白字符
     *
     * @param text 要检查的字符串
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当字符串没有实际内容时抛出此异常
     */
    public static void hasText(@Nullable String text, String message) {
        if (!StringUtils.hasText(text)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证字符串是否包含实际内容
     *
     * @param text 要检查的字符串
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当字符串没有实际内容时抛出此异常
     */
    public static void hasText(@Nullable String text, Supplier<String> messageSupplier) {
        if (!StringUtils.hasText(text)) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证文本不包含指定的子字符串
     *
     * @param textToSearch 要搜索的文本
     * @param substring 要查找的子字符串
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当文本包含指定子字符串时抛出此异常
     */
    public static void doesNotContain(@Nullable String textToSearch, String substring, String message) {
        if (StringUtils.hasLength(textToSearch) && StringUtils.hasLength(substring) &&
                textToSearch.contains(substring)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证文本不包含指定的子字符串
     *
     * @param textToSearch 要搜索的文本
     * @param substring 要查找的子字符串
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当文本包含指定子字符串时抛出此异常
     */
    public static void doesNotContain(@Nullable String textToSearch, String substring, Supplier<String> messageSupplier) {
        if (StringUtils.hasLength(textToSearch) && StringUtils.hasLength(substring) &&
                textToSearch.contains(substring)) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }
    /**
     * 确保给定的字符串不为空
     * 如果字符串为空，则抛出包含指定错误消息的异常
     *
     * @param str 可能为空的字符串，允许为null
     * @param message 当字符串为空时抛出的异常消息
     * @throws ServiceIllegalArgumentException 如果字符串为空，则抛出此异常，包含错误消息
     */
    public static void notEmpty(@Nullable CharSequence str, String message) {
        // 检查字符串是否为空或仅包含空格
        if (StrUtil.isBlank(str)) {
            // 如果字符串为空，则抛出异常
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 验证数组不为空
     * 检查数组不为null且包含至少一个元素
     *
     * @param array 要检查的数组
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当数组为空时抛出此异常
     */
    public static void notEmpty(@Nullable Object[] array, String message) {
        if (ObjectUtils.isEmpty(array)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证数组不为空
     *
     * @param array 要检查的数组
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当数组为空时抛出此异常
     */
    public static void notEmpty(@Nullable Object[] array, Supplier<String> messageSupplier) {
        if (ObjectUtils.isEmpty(array)) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证数组中不包含null元素
     * 注意：不检查数组是否为空
     *
     * @param array 要检查的数组
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当数组包含null元素时抛出此异常
     */
    public static void noNullElements(@Nullable Object[] array, String message) {
        if (Objects.nonNull(array)) {
            for (Object element : array) {
                if (Objects.isNull(element)) {
                    throw new ServiceIllegalArgumentException(message);
                }
            }
        }
    }

    /**
     * 使用消息提供者函数验证数组中不包含null元素
     *
     * @param array 要检查的数组
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当数组包含null元素时抛出此异常
     */
    public static void noNullElements(@Nullable Object[] array, Supplier<String> messageSupplier) {
        if (Objects.nonNull(array)) {
            for (Object element : array) {
                if (Objects.isNull(element)) {
                    throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
                }
            }
        }
    }

    /**
     * 验证集合不为空
     * 检查集合不为null且包含至少一个元素
     *
     * @param collection 要检查的集合
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当集合为空时抛出此异常
     */
    public static void notEmpty(@Nullable Collection<?> collection, String message) {
        if (CollectionUtils.isEmpty(collection)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证集合不为空
     *
     * @param collection 要检查的集合
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当集合为空时抛出此异常
     */
    public static void notEmpty(@Nullable Collection<?> collection, Supplier<String> messageSupplier) {
        if (CollectionUtils.isEmpty(collection)) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证Map不为空
     * 检查Map不为null且包含至少一个键值对
     *
     * @param map 要检查的Map
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当Map为空时抛出此异常
     */
    public static void notEmpty(@Nullable Map<?, ?> map, String message) {
        if (CollectionUtils.isEmpty(map)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }

    /**
     * 使用消息提供者函数验证Map不为空
     *
     * @param map 要检查的Map
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当Map为空时抛出此异常
     */
    public static void notEmpty(@Nullable Map<?, ?> map, Supplier<String> messageSupplier) {
        if (CollectionUtils.isEmpty(map)) {
            throw new ServiceIllegalArgumentException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证对象是否为指定类型的实例
     *
     * @param type 要检查的类型
     * @param obj 要检查的对象
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当对象不是指定类型的实例时抛出此异常
     */
    public static void isInstanceOf(Class<?> type, @Nullable Object obj, String message) {
        notNull(type, "Type to check against must not be null");
        if (!type.isInstance(obj)) {
            instanceCheckFailed(type, obj, message);
        }
    }

    /**
     * 使用消息提供者函数验证对象是否为指定类型的实例
     *
     * @param type 要检查的类型
     * @param obj 要检查的对象
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当对象不是指定类型的实例时抛出此异常
     */
    public static void isInstanceOf(Class<?> type, @Nullable Object obj, Supplier<String> messageSupplier) {
        notNull(type, "Type to check against must not be null");
        if (!type.isInstance(obj)) {
            instanceCheckFailed(type, obj, nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证对象是否为指定类型的实例（使用默认错误消息）
     *
     * @param type 要检查的类型
     * @param obj 要检查的对象
     * @throws ServiceIllegalArgumentException 当对象不是指定类型的实例时抛出此异常
     */
    public static void isInstanceOf(Class<?> type, @Nullable Object obj) {
        isInstanceOf(type, obj, "");
    }

    /**
     * 验证类型是否可赋值
     * 检查subType是否是superType的子类型
     *
     * @param superType 父类型
     * @param subType 子类型
     * @param message 错误消息
     * @throws ServiceIllegalArgumentException 当类型不可赋值时抛出此异常
     */
    public static void isAssignable(Class<?> superType, @Nullable Class<?> subType, String message) {
        notNull(superType, "Super type to check against must not be null");
        if (Objects.isNull(subType) || !superType.isAssignableFrom(subType)) {
            assignableCheckFailed(superType, subType, message);
        }
    }

    /**
     * 使用消息提供者函数验证类型是否可赋值
     *
     * @param superType 父类型
     * @param subType 子类型
     * @param messageSupplier 错误消息提供者
     * @throws ServiceIllegalArgumentException 当类型不可赋值时抛出此异常
     */
    public static void isAssignable(Class<?> superType, @Nullable Class<?> subType, Supplier<String> messageSupplier) {
        notNull(superType, "Super type to check against must not be null");
        if (Objects.isNull(subType) || !superType.isAssignableFrom(subType)) {
            assignableCheckFailed(superType, subType, nullSafeGet(messageSupplier));
        }
    }

    /**
     * 验证类型是否可赋值（使用默认错误消息）
     *
     * @param superType 父类型
     * @param subType 子类型
     * @throws ServiceIllegalArgumentException 当类型不可赋值时抛出此异常
     */
    public static void isAssignable(Class<?> superType, Class<?> subType) {
        isAssignable(superType, subType, "");
    }

    // 内部工具方法

    /**
     * 处理实例检查失败的情况
     */
    private static void instanceCheckFailed(Class<?> type, @Nullable Object obj, @Nullable String msg) {
        String className = (Objects.nonNull(obj) ? obj.getClass().getName() : "null");
        String result = "";
        boolean defaultMessage = true;
        if (StringUtils.hasLength(msg)) {
            if (endsWithSeparator(msg)) {
                result = msg + " ";
            }
            else {
                result = messageWithTypeName(msg, className);
                defaultMessage = false;
            }
        }
        if (defaultMessage) {
            result = result + ("Object of class [" + className + "] must be an instance of " + type);
        }
        throw new ServiceIllegalArgumentException(result);
    }

    /**
     * 处理类型赋值检查失败的情况
     */
    private static void assignableCheckFailed(Class<?> superType, @Nullable Class<?> subType, @Nullable String msg) {
        String result = "";
        boolean defaultMessage = true;
        if (StringUtils.hasLength(msg)) {
            if (endsWithSeparator(msg)) {
                result = msg + " ";
            }
            else {
                result = messageWithTypeName(msg, subType);
                defaultMessage = false;
            }
        }
        if (defaultMessage) {
            result = result + (subType + " is not assignable to " + superType);
        }
        throw new ServiceIllegalArgumentException(result);
    }

    /**
     * 检查字符串是否以分隔符结尾
     */
    private static boolean endsWithSeparator(String msg) {
        return (msg.endsWith(":") || msg.endsWith(";") || msg.endsWith(",") || msg.endsWith("."));
    }

    /**
     * 生成带有类型名称的消息
     */
    private static String messageWithTypeName(String msg, @Nullable Object typeName) {
        return msg + (msg.endsWith(" ") ? "" : ": ") + typeName;
    }

    /**
     * 安全获取消息提供者的消息
     */
    @Nullable
    private static String nullSafeGet(@Nullable Supplier<String> messageSupplier) {
        return (Objects.nonNull(messageSupplier) ? messageSupplier.get() : null);
    }

    // ==================== 业务特定断言方法 ====================
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^1[3-9]\\d{9}$");
    
    /**
     * 断言用户存在
     * 
     * @param user 用户对象
     * @param userId 用户ID
     */
    public static void userExists(Object user, Long userId) {
        if (Objects.isNull(user)) {
            throw new UserNotFoundException(userId);
        }
    }
    
    /**
     * 断言用户存在
     * 
     * @param user 用户对象
     * @param username 用户名
     */
    public static void userExists(Object user, String username) {
        if (Objects.isNull(user)) {
            throw new UserNotFoundException(username, "用户名");
        }
    }
    
    /**
     * 断言用户不存在
     * 
     * @param user 用户对象
     * @param username 用户名
     */
    public static void userNotExists(Object user, String username) {
        if (!Objects.isNull(user)) {
            throw new UserAlreadyExistsException(username, "用户名");
        }
    }
    
    /**
     * 断言资源存在
     * 
     * @param resource 资源对象
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     */
    public static void resourceExists(Object resource, Object resourceId, String resourceType) {
        if (Objects.isNull(resource)) {
            throw new ResourceNotFoundException(resourceId, resourceType);
        }
    }
    
    /**
     * 断言资源不存在
     * 
     * @param resource 资源对象
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     */
    public static void resourceNotExists(Object resource, Object resourceId, String resourceType) {
        if (!Objects.isNull(resource)) {
            throw new ResourceAlreadyExistsException(resourceId, resourceType);
        }
    }
    
    /**
     * 断言操作成功
     * 
     * @param success 操作结果
     * @param operation 操作名称
     */
    public static void operationSuccess(boolean success, String operation) {
        if (!success) {
            throw new OperationFailedException(operation, true);
        }
    }
    
    /**
     * 断言操作成功
     * 
     * @param success 操作结果
     * @param operation 操作名称
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     */
    public static void operationSuccess(boolean success, String operation, 
                                      String resourceType, Object resourceId) {
        if (!success) {
            throw new OperationFailedException(operation, resourceType, resourceId);
        }
    }
    
    /**
     * 断言操作允许
     * 
     * @param allowed 是否允许
     * @param operation 操作名称
     * @param reason 不允许原因
     */
    public static void operationAllowed(boolean allowed, String operation, String reason) {
        if (!allowed) {
            throw new OperationNotAllowedException(operation, reason);
        }
    }
    
    /**
     * 断言对象满足验证注解要求
     * 
     * @param object 待验证对象
     * @param <T> 对象类型
     */
    public static <T> void valid(T object) {
        ValidatorUtils.validate(object);
    }
    
    /**
     * 断言对象满足指定分组的验证注解要求
     * 
     * @param object 待验证对象
     * @param groups 验证分组
     * @param <T> 对象类型
     */
    public static <T> void valid(T object, Class<?>... groups) {
        ValidatorUtils.validate(object, groups);
    }
    
    /**
     * 断言是有效的邮箱格式
     * 
     * @param email 邮箱地址
     * @param message 错误消息
     */
    public static void isValidEmail(String email, String message) {
        if (Objects.isNull(email) || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new ServiceIllegalArgumentException(message);
        }
    }
    
    /**
     * 断言是有效的手机号格式
     * 
     * @param phone 手机号
     * @param message 错误消息
     */
    public static void isValidPhone(String phone, String message) {
        if (Objects.isNull(phone) || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new ServiceIllegalArgumentException(message);
        }
    }
    
    /**
     * 断言时间在指定时间之前
     * 
     * @param time 待检查时间
     * @param reference 参考时间
     * @param message 错误消息
     */
    public static void isBefore(Date time, Date reference, String message) {
        if (Objects.isNull(time) || Objects.isNull(reference) || !time.before(reference)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }
    
    /**
     * 断言时间在指定时间之后
     * 
     * @param time 待检查时间
     * @param reference 参考时间
     * @param message 错误消息
     */
    public static void isAfter(Date time, Date reference, String message) {
        if (Objects.isNull(time) || Objects.isNull(reference) || !time.after(reference)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }
    
    /**
     * 断言时间在指定时间之前
     * 
     * @param time 待检查时间
     * @param reference 参考时间
     * @param message 错误消息
     */
    public static void isBefore(LocalDateTime time, LocalDateTime reference, String message) {
        if (Objects.isNull(time) || Objects.isNull(reference) || !time.isBefore(reference)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }
    
    /**
     * 断言时间在指定时间之后
     * 
     * @param time 待检查时间
     * @param reference 参考时间
     * @param message 错误消息
     */
    public static void isAfter(LocalDateTime time, LocalDateTime reference, String message) {
        if (Objects.isNull(time) || Objects.isNull(reference) || !time.isAfter(reference)) {
            throw new ServiceIllegalArgumentException(message);
        }
    }
    
    /**
     * 断言集合不为空且大小符合要求
     * 
     * @param collection 集合
     * @param minSize 最小大小
     * @param maxSize 最大大小
     * @param message 错误消息
     */
    public static void hasSize(Collection<?> collection, int minSize, int maxSize, String message) {
        if (Objects.isNull(collection) || collection.size() < minSize || collection.size() > maxSize) {
            throw new ServiceIllegalArgumentException(message);
        }
    }
}
