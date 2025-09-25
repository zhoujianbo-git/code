package com.itzhou.express_delivery.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 登录响应DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {
    
    /**
     * JWT访问令牌
     */
    private String token;
    
    /**
     * 用户信息
     */
    private UserInfoDTO user;
    
    /**
     * 用户信息DTO
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserInfoDTO {
        private Integer userId;
        private String username;
        private String realName;
        private String role;
        private String phone;
        private String studentId;
    }
}