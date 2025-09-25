package com.itzhou.express_delivery.enums;

import lombok.Getter;

/**
 * 支付状态枚举
 * @author 32584
 */
@Getter
public enum PaymentStatus {
    PENDING("pending", "待支付"),
    COMPLETED("completed", "支付成功"),
    FAILED("failed", "支付失败"),
    REFUNDED("refunded", "已退款");

    private final String code;
    private final String description;

    PaymentStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     */
    public static PaymentStatus fromCode(String code) {
        for (PaymentStatus status : PaymentStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的支付状态: " + code);
    }
}