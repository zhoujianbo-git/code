package com.itzhou.express_delivery.dto;

import lombok.Data;
import java.util.Date;

/**
 * 地址响应DTO
 */
@Data
public class AddressResponseDTO {
    
    private Integer addressId;
    
    private String addressName;
    
    private String campus;
    
    private String building;
    
    private String room;
    
    private Boolean isDefault;
    
    private Date createdAt;
    
    private Date updatedAt;
}