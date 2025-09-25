package com.itzhou.express_delivery.common;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {
    
    // 系统级错误 (1000-1999)
    SYSTEM_ERROR(1000, "系统内部错误"),
    PARAM_ERROR(1001, "参数错误"),
    VALIDATION_ERROR(1002, "参数校验失败"),
    INVALID_PARAMETER(1003, "无效参数"),
    REQUEST_METHOD_NOT_SUPPORTED(1004, "请求方法不支持"),
    MEDIA_TYPE_NOT_SUPPORTED(1005, "媒体类型不支持"),
    MISSING_REQUEST_PARAM(1006, "缺少请求参数"),
    MISSING_REQUEST_BODY(1007, "缺少请求体"),
    REQUEST_TIMEOUT(1008, "请求超时"),
    TOO_MANY_REQUESTS(1009, "请求过于频繁"),
    
    // 认证授权错误 (2000-2999)
    UNAUTHORIZED(2000, "未授权访问"),
    TOKEN_INVALID(2001, "Token无效"),
    TOKEN_EXPIRED(2002, "Token已过期"),
    TOKEN_MISSING(2003, "Token缺失"),
    FORBIDDEN(2004, "权限不足"),
    LOGIN_REQUIRED(2005, "请先登录"),
    ACCOUNT_DISABLED(2006, "账户已被禁用"),
    ACCOUNT_LOCKED(2007, "账户已被锁定"),
    PASSWORD_ERROR(2008, "密码错误"),
    
    // 用户相关错误 (3000-3999)
    USER_NOT_FOUND(3000, "用户不存在"),
    USER_ALREADY_EXISTS(3001, "用户已存在"),
    USERNAME_ALREADY_EXISTS(3002, "用户名已存在"),
    PHONE_ALREADY_EXISTS(3003, "手机号已存在"),
    EMAIL_ALREADY_EXISTS(3004, "邮箱已存在"),
    USER_INFO_INCOMPLETE(3005, "用户信息不完整"),
    OLD_PASSWORD_ERROR(3006, "原密码错误"),
    PASSWORD_SAME_AS_OLD(3007, "新密码不能与原密码相同"),
    USER_STATUS_ABNORMAL(3008, "用户状态异常"),
    USER_NOT_LOGIN(3009,"用户未登录"),
    
    // 地址相关错误 (4000-4999)
    ADDRESS_NOT_FOUND(4000, "地址不存在"),
    ADDRESS_LIMIT_EXCEEDED(4001, "地址数量超出限制"),
    DEFAULT_ADDRESS_REQUIRED(4002, "必须设置默认地址"),
    CANNOT_DELETE_DEFAULT_ADDRESS(4003, "不能删除默认地址"),
    ADDRESS_PERMISSION_DENIED(4004, "无权限操作该地址"),
    
    // 订单相关错误 (5000-5999)
    ORDER_NOT_FOUND(5000, "订单不存在"),
    ORDER_STATUS_ERROR(5001, "订单状态错误"),
    ORDER_CANNOT_CANCEL(5002, "订单无法取消"),
    ORDER_ALREADY_ACCEPTED(5003, "订单已被接单"),
    ORDER_ALREADY_COMPLETED(5004, "订单已完成"),
    ORDER_PERMISSION_DENIED(5005, "无权限操作该订单"),
    ORDER_AMOUNT_ERROR(5006, "订单金额错误"),
    ORDER_EXPIRED(5007, "订单已过期"),
    ORDER_CANNOT_MODIFY(5008, "订单无法修改"),
    ORDER_CREATE_FAILED(5009, "订单创建失败"),
    ORDER_UPDATE_FAILED(5010, "订单更新失败"),
    ORDER_TYPE_NOT_FOUND(5011, "订单类型不存在"),
    ORDER_STATUS_TRANSITION_INVALID(5012, "订单状态转换无效"),
    INVALID_CONFIRMATION_CODE(5013, "确认码无效"),
    
    // 代取相关错误 (6000-6999)
    ACCEPTANCE_NOT_FOUND(6000, "代取记录不存在"),
    ACCEPTANCE_ALREADY_EXISTS(6001, "已接受该订单"),
    ACCEPTANCE_PERMISSION_DENIED(6002, "无权限操作该代取记录"),
    CANNOT_ACCEPT_OWN_ORDER(6003, "不能接受自己的订单"),
    ACCEPTANCE_LIMIT_EXCEEDED(6004, "接单数量超出限制"),
    ACCEPTANCE_STATUS_ERROR(6005, "代取状态错误"),
    COURIER_NOT_AVAILABLE(6006, "代取员不可用"),
    
    // 支付相关错误 (7000-7999)
    PAYMENT_NOT_FOUND(7000, "支付记录不存在"),
    PAYMENT_ALREADY_EXISTS(7001, "支付记录已存在"),
    PAYMENT_STATUS_ERROR(7002, "支付状态错误"),
    INSUFFICIENT_BALANCE(7003, "余额不足"),
    PAYMENT_AMOUNT_ERROR(7004, "支付金额错误"),
    PAYMENT_TIMEOUT(7005, "支付超时"),
    PAYMENT_FAILED(7006, "支付失败"),
    WITHDRAWAL_AMOUNT_ERROR(7007, "提现金额错误"),
    WITHDRAWAL_LIMIT_EXCEEDED(7008, "提现金额超出限制"),
    WITHDRAWAL_FAILED(7009, "提现失败"),
    ACCOUNT_BALANCE_ERROR(7010, "账户余额异常"),
    INVALID_PAYMENT_METHOD(7011, "无效的支付方式"),
    PAYMENT_CREATE_FAILED(7012, "支付订单创建失败"),
    PAYMENT_NOT_COMPLETED(7013, "支付未完成"),
    REFUND_AMOUNT_EXCEEDED(7014, "退款金额超过支付金额"),
    REFUND_FAILED(7015, "退款失败"),
    
    // 评价相关错误 (8000-8999)
    RATING_NOT_FOUND(8000, "评价不存在"),
    RATING_ALREADY_EXISTS(8001, "已评价过该订单"),
    RATING_PERMISSION_DENIED(8002, "无权限评价"),
    RATING_SCORE_ERROR(8003, "评分错误"),
    CANNOT_RATE_INCOMPLETE_ORDER(8004, "订单未完成，无法评价"),
    
    // 通知相关错误 (9000-9999)
    NOTIFICATION_NOT_FOUND(9000, "通知不存在"),
    NOTIFICATION_PERMISSION_DENIED(9001, "无权限操作该通知"),
    NOTIFICATION_SEND_FAILED(9002, "通知发送失败"),
    
    // 物品类型相关错误 (10000-10999)
    ITEM_TYPE_NOT_FOUND(10000, "物品类型不存在"),
    ITEM_TYPE_ALREADY_EXISTS(10001, "物品类型已存在"),
    ITEM_TYPE_IN_USE(10002, "物品类型正在使用中，无法删除"),
    
    // 文件相关错误 (11000-11999)
    FILE_NOT_FOUND(11000, "文件不存在"),
    FILE_UPLOAD_FAILED(11001, "文件上传失败"),
    FILE_TYPE_NOT_SUPPORTED(11002, "文件类型不支持"),
    FILE_SIZE_EXCEEDED(11003, "文件大小超出限制"),
    
    // 数据库相关错误 (12000-12999)
    DATABASE_ERROR(12000, "数据库操作失败"),
    DATA_NOT_FOUND(12001, "数据不存在"),
    DATA_ALREADY_EXISTS(12002, "数据已存在"),
    DATA_INTEGRITY_VIOLATION(12003, "数据完整性约束违反"),
    OPTIMISTIC_LOCK_ERROR(12004, "数据已被其他用户修改"),
    
    // 外部服务错误 (13000-13999)
    EXTERNAL_SERVICE_ERROR(13000, "外部服务调用失败"),
    SMS_SEND_FAILED(13001, "短信发送失败"),
    EMAIL_SEND_FAILED(13002, "邮件发送失败"),
    THIRD_PARTY_PAYMENT_ERROR(13003, "第三方支付服务异常");
    
    /**
     * 错误码
     */
    private final Integer code;
    
    /**
     * 错误消息
     */
    private final String message;
    
    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}