package com.itzhou.express_delivery.util;

import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.exception.BusinessException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 验证工具类
 */
@Component
public class ValidationUtil {
    
    @Autowired
    private Validator validator;
    
    /**
     * 验证对象
     * 
     * @param object 待验证对象
     * @param groups 验证组
     * @throws BusinessException 验证失败时抛出业务异常
     */
    public void validate(Object object, Class<?>... groups) {
        Set<ConstraintViolation<Object>> violations = validator.validate(object, groups);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            throw BusinessException.of(ErrorCode.VALIDATION_ERROR, message);
        }
    }
    
    /**
     * 验证对象属性
     * 
     * @param object 待验证对象
     * @param propertyName 属性名
     * @param groups 验证组
     * @throws BusinessException 验证失败时抛出业务异常
     */
    public void validateProperty(Object object, String propertyName, Class<?>... groups) {
        Set<ConstraintViolation<Object>> violations = validator.validateProperty(object, propertyName, groups);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            throw BusinessException.of(ErrorCode.VALIDATION_ERROR, message);
        }
    }
    
    /**
     * 验证属性值
     * 
     * @param beanType Bean类型
     * @param propertyName 属性名
     * @param value 属性值
     * @param groups 验证组
     * @throws BusinessException 验证失败时抛出业务异常
     */
    public <T> void validateValue(Class<T> beanType, String propertyName, Object value, Class<?>... groups) {
        Set<ConstraintViolation<T>> violations = validator.validateValue(beanType, propertyName, value, groups);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            throw BusinessException.of(ErrorCode.VALIDATION_ERROR, message);
        }
    }
    
    /**
     * 检查对象是否有效
     * 
     * @param object 待验证对象
     * @param groups 验证组
     * @return 是否有效
     */
    public boolean isValid(Object object, Class<?>... groups) {
        Set<ConstraintViolation<Object>> violations = validator.validate(object, groups);
        return violations.isEmpty();
    }
    
    /**
     * 获取验证错误信息
     * 
     * @param object 待验证对象
     * @param groups 验证组
     * @return 错误信息列表
     */
    public Set<String> getValidationMessages(Object object, Class<?>... groups) {
        Set<ConstraintViolation<Object>> violations = validator.validate(object, groups);
        return violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());
    }
}