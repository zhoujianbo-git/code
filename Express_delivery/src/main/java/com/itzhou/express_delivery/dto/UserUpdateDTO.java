package com.itzhou.express_delivery.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户信息更新DTO
 */
@Data
public class UserUpdateDTO {
    
    @Size(max = 10, message = "真实姓名不能超过10个字符")
    private String realName;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Pattern(regexp = "^\\d{8,12}$", message = "学号格式不正确")
    private String studentId;
    
    @Size(max = 255, message = "头像URL长度不能超过255个字符")
    private String avatarUrl;
}