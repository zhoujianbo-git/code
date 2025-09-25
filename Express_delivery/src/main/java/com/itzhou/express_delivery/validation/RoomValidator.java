package com.itzhou.express_delivery.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * 房间号验证器
 */
public class RoomValidator implements ConstraintValidator<Room, String> {
    
    // 房间号正则表达式（支持数字、字母组合）
    private static final Pattern ROOM_PATTERN = Pattern.compile("^[a-zA-Z0-9\\-]{1,10}$");
    
    private boolean nullable;
    
    @Override
    public void initialize(Room constraintAnnotation) {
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
        if (value.length() > 10) {
            return false;
        }
        
        // 验证格式
        return ROOM_PATTERN.matcher(value).matches();
    }
    
    /**
     * 静态验证方法
     */
    public static void validateRoom(String room) {
        if (room != null) {
            if (room.length() > 10) {
                throw new IllegalArgumentException("房间号不能超过10个字符");
            }
            if (!ROOM_PATTERN.matcher(room).matches()) {
                throw new IllegalArgumentException("房间号格式不正确，只能包含字母、数字和连字符");
            }
        }
    }
    
    /**
     * 标准化房间号
     */
    public static String standardizeRoom(String room) {
        if (!StringUtils.hasText(room)) {
            return room;
        }
        return room.trim().toUpperCase();
    }
}