package com.itzhou.express_delivery.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * 楼栋验证器
 */
public class BuildingValidator implements ConstraintValidator<Building, String> {
    
    // 楼栋名称正则表达式（支持数字+楼、字母+楼、中文楼栋名）
    private static final Pattern BUILDING_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5a-zA-Z0-9]{1,20}[楼栋]?$");
    
    private boolean nullable;
    
    @Override
    public void initialize(Building constraintAnnotation) {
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
        
        // 验证长度
        if (value.length() > 20) {
            return false;
        }
        
        // 验证格式
        return BUILDING_PATTERN.matcher(value).matches();
    }
    
    /**
     * 静态验证方法
     */
    public static void validateBuilding(String building) {
        if (building != null) {
            if (building.length() > 20) {
                throw new IllegalArgumentException("楼栋名称不能超过20个字符");
            }
            if (!BUILDING_PATTERN.matcher(building).matches()) {
                throw new IllegalArgumentException("楼栋格式不正确");
            }
        }
    }
    
    /**
     * 标准化楼栋名称
     */
    public static String standardizeBuilding(String building) {
        if (!StringUtils.hasText(building)) {
            return building;
        }
        
        String standardBuilding = building.trim();
        if (!standardBuilding.endsWith("楼") && !standardBuilding.endsWith("栋")) {
            // 如果是纯数字，添加"楼"
            if (standardBuilding.matches("\\d+")) {
                standardBuilding += "楼";
            }
        }
        return standardBuilding;
    }
}