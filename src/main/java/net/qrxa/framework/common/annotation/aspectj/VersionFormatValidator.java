package net.qrxa.framework.common.annotation.aspectj;

import cn.hutool.core.util.StrUtil;
import net.qrxa.framework.common.annotation.VersionFormat;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * 版本号格式校验器
 * 校验版本号是否符合 x.y 格式
 *
 * @date 2024/01/01
 */
public class VersionFormatValidator implements ConstraintValidator<VersionFormat, String> {

    /**
     * 版本号格式正则表达式：x.y
     * x: 主版本号，1-3位数字
     * y: 次版本号，1-3位数字
     */
    private static final Pattern VERSION_PATTERN = Pattern.compile("^\\d{1,3}\\.\\d{1,3}$");

    @Override
    public void initialize(VersionFormat constraintAnnotation) {
        // 初始化方法，可以在这里进行一些配置
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 空值由其他注解处理（@NotBlank等）
        if (StrUtil.isBlank(value)) {
            return true;
        }

        // 使用正则表达式校验版本号格式
        return VERSION_PATTERN.matcher(value).matches();
    }
}
