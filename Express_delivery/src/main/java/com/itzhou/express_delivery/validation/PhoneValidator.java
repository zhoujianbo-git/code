package com.itzhou.express_delivery.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * 手机号验证器
 */
public class PhoneValidator implements ConstraintValidator<Phone, String> {
    
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    private boolean nullable;
    
    @Override
    public void initialize(Phone constraintAnnotation) {
        this.nullable = constraintAnnotation.nullable();
    }
    
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 如果允许为空且值为空，则验证通过
        if (nullable && !StringUtils.hasText(value)) {
            return true;
        }
        
        // 如果不允许为空且值为空，则验证失败
        if (!nullable && !StringUtils.hasText(value)) {
            return false;
        }
        
        // 验证手机号格式
        return PHONE_PATTERN.matcher(value).matches();
    }
}