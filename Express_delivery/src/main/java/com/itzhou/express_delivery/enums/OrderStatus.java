package com.itzhou.express_delivery.enums;

import lombok.Getter;

/**
 * 订单状态枚举
 */
@Getter
public enum OrderStatus {

    PENDING("PENDING", "待接单"),
    ACCEPTED("ACCEPTED", "已接单"),
    IN_DELIVERY("IN_DELIVERY", "配送中"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消");
    
    private final String code;
    private final String description;
    
    OrderStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    /**
     * 根据代码获取枚举
     */
    public static OrderStatus fromCode(String code) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的订单状态: " + code);
    }
    
    /**
     * 检查状态转换是否合法
     */
    public boolean canTransitionTo(OrderStatus targetStatus) {
        switch (this) {
            case PENDING:
                return targetStatus == ACCEPTED || targetStatus == CANCELLED;
            case ACCEPTED:
                return targetStatus == IN_DELIVERY || targetStatus == CANCELLED;
            case IN_DELIVERY:
                return targetStatus == COMPLETED;
            case COMPLETED:
            case CANCELLED:
                return false;
            default:
                return false;
        }
    }
}