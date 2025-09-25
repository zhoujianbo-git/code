package com.itzhou.express_delivery.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户信息响应DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoResponseDTO {
    
    private Integer userId;
    private String username;
    private String realName;
    private String phone;
    private String studentId;
    private String role;
    private String avatarUrl;
    private BigDecimal balance;
    private String status;
    private Date createdAt;
    private Date updatedAt;
}