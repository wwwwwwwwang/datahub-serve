package net.qrxa.framework.common.validation;

import net.qrxa.framework.common.exception.ServiceIllegalArgumentException;
import org.springframework.validation.annotation.Validated;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 验证工具类
 * 结合Bean Validation和断言使用，提供便捷的验证方法
 * 
 * @author qrxa
 * @date 2024/01/01
 */
public class ValidatorUtils {
    private static final Validator validator;
    
    static {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }
    
    /**
     * 验证对象
     * 
     * @param obj 待验证对象
     * @param <T> 对象类型
     * @throws ServiceIllegalArgumentException 验证失败时抛出此异常
     */
    public static <T> void validate(T obj) {
        if (obj == null) {
            throw new ServiceIllegalArgumentException("验证对象不能为空");
        }
        
        Set<ConstraintViolation<T>> violations = validator.validate(obj);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining(", "));
            throw new ServiceIllegalArgumentException(message);
        }
    }
    
    /**
     * 验证对象的指定分组
     * 
     * @param obj 待验证对象
     * @param groups 验证分组
     * @param <T> 对象类型
     * @throws ServiceIllegalArgumentException 验证失败时抛出此异常
     */
    public static <T> void validate(T obj, Class<?>... groups) {
        if (obj == null) {
            throw new ServiceIllegalArgumentException("验证对象不能为空");
        }
        
        Set<ConstraintViolation<T>> violations = validator.validate(obj, groups);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining(", "));
            throw new ServiceIllegalArgumentException(message);
        }
    }
    
    /**
     * 验证对象的指定属性
     * 
     * @param obj 待验证对象
     * @param propertyName 属性名
     * @param <T> 对象类型
     * @throws ServiceIllegalArgumentException 验证失败时抛出此异常
     */
    public static <T> void validateProperty(T obj, String propertyName) {
        if (obj == null) {
            throw new ServiceIllegalArgumentException("验证对象不能为空");
        }
        
        Set<ConstraintViolation<T>> violations = validator.validateProperty(obj, propertyName);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining(", "));
            throw new ServiceIllegalArgumentException(message);
        }
    }
} 