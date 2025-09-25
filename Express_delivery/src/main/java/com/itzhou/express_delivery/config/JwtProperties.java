package com.itzhou.express_delivery.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    
    /**
     * JWT密钥
     */
    private String secret = "express-delivery-secret-key-for-jwt-token-generation-2024";
    
    /**
     * 访问Token过期时间（小时）
     */
    private Long expiration = 24L;
    
    /**
     * 刷新Token过期时间（小时）
     */
    private Long refreshExpiration = 168L;
}