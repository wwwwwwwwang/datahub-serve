package net.qrxa.framework.common.annotation.aspectj;

import net.qrxa.framework.common.annotation.MaxImageCount;
import org.springframework.util.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * 图片数量限制验证器
 * 验证逗号分隔的图片路径字符串中图片数量不超过指定值
 *
 * @author DataHub Team
 * @date 2024/01/01
 */
public class MaxImageCountValidator implements ConstraintValidator<MaxImageCount, String> {

    private int maxCount;

    @Override
    public void initialize(MaxImageCount constraintAnnotation) {
        this.maxCount = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 如果值为空或空字符串，认为是有效的（由其他注解处理必填验证）
        if (!StringUtils.hasText(value)) {
            return true;
        }

        // 按逗号分割并统计图片数量
        String[] imagePaths = value.split(",");
        int imageCount = 0;

        // 统计非空路径的数量
        for (String path : imagePaths) {
            if (StringUtils.hasText(path.trim())) {
                imageCount++;
            }
        }

        return imageCount <= maxCount;
    }
}
