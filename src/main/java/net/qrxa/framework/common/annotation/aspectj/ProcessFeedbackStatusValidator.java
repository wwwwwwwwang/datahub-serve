package net.qrxa.framework.common.annotation.aspectj;

import net.qrxa.framework.common.annotation.ProcessFeedbackStatus;
import net.qrxa.model.enums.FeedbackStatus;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * 处理反馈状态验证器
 * 验证处理反馈时状态只能是已解决或已忽略
 *
 * @author DataHub Team
 * @date 2024/01/01
 */
public class ProcessFeedbackStatusValidator implements ConstraintValidator<ProcessFeedbackStatus, FeedbackStatus> {

    @Override
    public void initialize(ProcessFeedbackStatus constraintAnnotation) {
        // 初始化方法，无需特殊处理
    }

    @Override
    public boolean isValid(FeedbackStatus value, ConstraintValidatorContext context) {
        // 如果值为空，由其他注解处理必填验证
        if (value == null) {
            return true;
        }

        // 只允许已解决或已忽略状态
        return FeedbackStatus.RESOLVED.equals(value) || FeedbackStatus.IGNORED.equals(value);
    }
}

