package com.itzhou.express_delivery.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 用户状态更新DTO
 */
@Data
public class UserStatusUpdateDTO {
    
    @NotBlank(message = "用户状态不能为空")
    @Pattern(regexp = "^(ACTIVE|INACTIVE|SUSPENDED)$", message = "用户状态必须是ACTIVE、INACTIVE或SUSPENDED")
    private String status;
    
    private String reason; // 状态变更原因
}