package com.itzhou.express_delivery.service;

import com.itzhou.express_delivery.dto.*;

/**
 * 支付服务接口
 * @author 32584
 */
public interface PaymentService {
    
    /**
     * 创建支付订单
     * @param requestDTO 支付订单请求DTO
     * @return 支付订单响应DTO
     */
    PaymentOrderResponseDTO createPaymentOrder(PaymentOrderRequestDTO requestDTO);
    
    /**
     * 查询支付状态
     * @param paymentId 支付ID
     * @return 支付状态DTO
     */
    PaymentStatusDTO getPaymentStatus(Integer paymentId);
    
    /**
     * 根据订单ID查询支付状态
     * @param orderId 订单ID
     * @return 支付状态DTO
     */
    PaymentStatusDTO getPaymentStatusByOrderId(Integer orderId);
    
    /**
     * 处理支付回调
     * @param transactionId 第三方交易ID
     * @param callbackDTO 支付回调DTO
     * @return 处理结果
     */
    boolean handlePaymentCallback(String transactionId, PaymentCallbackDTO callbackDTO);
    
    /**
     * 处理退款
     * @param requestDTO 退款请求DTO
     * @return 退款响应DTO
     */
    RefundResponseDTO processRefund(RefundRequestDTO requestDTO);
    
    /**
     * 验证支付回调签名
     * @param callbackDTO 支付回调DTO
     * @return 验证结果
     */
    boolean verifyCallbackSignature(PaymentCallbackDTO callbackDTO);
}