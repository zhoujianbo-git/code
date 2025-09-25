package com.itzhou.express_delivery.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 枚举值验证器
 */
public class EnumValueValidator implements ConstraintValidator<EnumValue, String> {
    
    private Set<String> enumValues;
    private boolean nullable;
    
    @Override
    public void initialize(EnumValue constraintAnnotation) {
        this.nullable = constraintAnnotation.nullable();
        this.enumValues = Arrays.stream(constraintAnnotation.enumClass().getEnumConstants())
                .map(Enum::name)
                .collect(Collectors.toSet());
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
        
        // 验证枚举值
        return enumValues.contains(value);
    }
}