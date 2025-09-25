package com.itzhou.express_delivery.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 校区验证器
 */
public class CampusValidator implements ConstraintValidator<Campus, String> {
    
    // 支持的校区列表
    private static final List<String> VALID_CAMPUSES = Arrays.asList(
            "东校区", "西校区", "南校区", "北校区", "主校区", "新校区"
    );
    
    private boolean nullable;
    
    @Override
    public void initialize(Campus constraintAnnotation) {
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
        
        // 验证校区
        return VALID_CAMPUSES.contains(value);
    }
    
    /**
     * 获取支持的校区列表
     */
    public static List<String> getSupportedCampuses() {
        return new ArrayList<>(VALID_CAMPUSES);
    }
    
    /**
     * 静态验证方法
     */
    public static void validateCampus(String campus) {
        if (campus != null && !VALID_CAMPUSES.contains(campus)) {
            throw new IllegalArgumentException("不支持的校区: " + campus);
        }
    }
    
    /**
     * 标准化校区名称
     */
    public static String standardizeCampus(String campus) {
        if (!StringUtils.hasText(campus)) {
            return campus;
        }
        return campus.trim();
    }
}