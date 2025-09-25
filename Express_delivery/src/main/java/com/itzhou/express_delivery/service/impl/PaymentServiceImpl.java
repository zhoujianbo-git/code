package com.itzhou.express_delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.entity.Orders;
import com.itzhou.express_delivery.entity.Payments;
import com.itzhou.express_delivery.enums.PaymentMethod;
import com.itzhou.express_delivery.enums.PaymentStatus;
import com.itzhou.express_delivery.exception.BusinessException;
import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.mapper.OrdersMapper;
import com.itzhou.express_delivery.mapper.PaymentsMapper;
import com.itzhou.express_delivery.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 支付服务实现类
 * @author 32584
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl extends ServiceImpl<PaymentsMapper, Payments> implements PaymentService {
    
    private final PaymentsMapper paymentsMapper;
    private final OrdersMapper ordersMapper;
    
    @Override
    @Transactional
    public PaymentOrderResponseDTO createPaymentOrder(PaymentOrderRequestDTO requestDTO) {
        // 验证订单是否存在
        Orders order = ordersMapper.selectById(requestDTO.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 验证支付方式
        try {
            PaymentMethod.fromCode(requestDTO.getPaymentMethod());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.INVALID_PAYMENT_METHOD);
        }
        
        // 检查是否已存在待支付的订单
        LambdaQueryWrapper<Payments> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payments::getOrderId, requestDTO.getOrderId())
               .eq(Payments::getStatus, PaymentStatus.PENDING.getCode());
        Payments existingPayment = paymentsMapper.selectOne(wrapper);
        
        if (existingPayment != null) {
            // 如果已存在待支付订单，返回现有支付信息
            return buildPaymentOrderResponse(existingPayment);
        }
        
        // 创建新的支付订单
        Payments payment = new Payments();
        payment.setOrderId(requestDTO.getOrderId());
        payment.setAmount(requestDTO.getAmount());
        payment.setPaymentMethod(requestDTO.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING.getCode());
        payment.setTransactionId(generateTransactionId());
        payment.setCreatedAt(LocalDateTime.now());
        
        // 保存支付订单
        if (paymentsMapper.insert(payment) <= 0) {
            throw new BusinessException(ErrorCode.PAYMENT_CREATE_FAILED);
        }
        
        PaymentOrderResponseDTO response = buildPaymentOrderResponse(payment);
        
        // 根据支付方式生成支付链接或二维码
        generatePaymentInfo(response, requestDTO);
        
        return response;
    }
    
    @Override
    public PaymentStatusDTO getPaymentStatus(Integer paymentId) {
        Payments payment = paymentsMapper.selectById(paymentId);
        if (payment == null) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND);
        }
        
        PaymentStatusDTO statusDTO = new PaymentStatusDTO();
        BeanUtils.copyProperties(payment, statusDTO);
        return statusDTO;
    }
    
    @Override
    public PaymentStatusDTO getPaymentStatusByOrderId(Integer orderId) {
        LambdaQueryWrapper<Payments> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payments::getOrderId, orderId)
               .orderByDesc(Payments::getCreatedAt)
               .last("LIMIT 1");
        
        Payments payment = paymentsMapper.selectOne(wrapper);
        if (payment == null) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND);
        }
        
        PaymentStatusDTO statusDTO = new PaymentStatusDTO();
        BeanUtils.copyProperties(payment, statusDTO);
        return statusDTO;
    }
    
    @Override
    @Transactional
    public boolean handlePaymentCallback(String transactionId, PaymentCallbackDTO callbackDTO) {
        // 根据交易ID查找支付记录
        LambdaQueryWrapper<Payments> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payments::getTransactionId, transactionId);
        Payments payment = paymentsMapper.selectOne(wrapper);
        
        if (payment == null) {
            log.error("支付回调处理失败：未找到交易ID为 {} 的支付记录", transactionId);
            return false;
        }
        
        // 验证回调签名
        if (!verifyCallbackSignature(callbackDTO)) {
            log.error("支付回调处理失败：签名验证失败，交易ID: {}", transactionId);
            return false;
        }
        
        // 更新支付状态
        payment.setStatus(callbackDTO.getStatus());
        if (PaymentStatus.COMPLETED.getCode().equals(callbackDTO.getStatus())) {
            payment.setPaidAt(callbackDTO.getPaidAt());
        }
        
        int updateResult = paymentsMapper.updateById(payment);
        if (updateResult > 0) {
            log.info("支付回调处理成功：交易ID: {}, 状态: {}", transactionId, callbackDTO.getStatus());
            return true;
        } else {
            log.error("支付回调处理失败：更新支付状态失败，交易ID: {}", transactionId);
            return false;
        }
    }
    
    @Override
    @Transactional
    public RefundResponseDTO processRefund(RefundRequestDTO requestDTO) {
        // 查找支付记录
        Payments payment = paymentsMapper.selectById(requestDTO.getPaymentId());
        if (payment == null) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_FOUND);
        }
        
        // 验证支付状态
        if (!PaymentStatus.COMPLETED.getCode().equals(payment.getStatus())) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_COMPLETED);
        }
        
        // 验证退款金额
        if (requestDTO.getRefundAmount().compareTo(payment.getAmount()) > 0) {
            throw new BusinessException(ErrorCode.REFUND_AMOUNT_EXCEEDED);
        }
        
        // 调用第三方退款接口（这里模拟）
        boolean refundSuccess = callThirdPartyRefund(payment, requestDTO);
        
        if (refundSuccess) {
            // 更新支付状态为已退款
            payment.setStatus(PaymentStatus.REFUNDED.getCode());
            paymentsMapper.updateById(payment);
            
            // 构建退款响应
            RefundResponseDTO response = new RefundResponseDTO();
            response.setPaymentId(payment.getPaymentId());
            response.setOrderId(payment.getOrderId());
            response.setRefundAmount(requestDTO.getRefundAmount());
            response.setRefundStatus("success");
            response.setRefundTransactionId(generateRefundTransactionId());
            response.setRefundReason(requestDTO.getRefundReason());
            response.setRefundAt(LocalDateTime.now());
            
            return response;
        } else {
            throw new BusinessException(ErrorCode.REFUND_FAILED);
        }
    }
    
    @Override
    public boolean verifyCallbackSignature(PaymentCallbackDTO callbackDTO) {
        // 这里应该实现具体的签名验证逻辑
        // 不同的支付方式有不同的签名验证方法
        // 这里简化处理，实际项目中需要根据具体的支付平台实现
        return callbackDTO.getSignature() != null && !callbackDTO.getSignature().isEmpty();
    }
    
    /**
     * 构建支付订单响应DTO
     */
    private PaymentOrderResponseDTO buildPaymentOrderResponse(Payments payment) {
        PaymentOrderResponseDTO response = new PaymentOrderResponseDTO();
        BeanUtils.copyProperties(payment, response);
        return response;
    }
    
    /**
     * 生成支付信息（支付链接或二维码）
     */
    private void generatePaymentInfo(PaymentOrderResponseDTO response, PaymentOrderRequestDTO requestDTO) {
        PaymentMethod method = PaymentMethod.fromCode(requestDTO.getPaymentMethod());
        
        switch (method) {
            case ALIPAY:
                response.setPaymentUrl("https://openapi.alipay.com/gateway.do?..." + response.getTransactionId());
                response.setQrCode("alipay_qr_" + response.getTransactionId());
                break;
            case WECHAT:
                response.setPaymentUrl("https://api.mch.weixin.qq.com/pay/unifiedorder?..." + response.getTransactionId());
                response.setQrCode("wechat_qr_" + response.getTransactionId());
                break;
            case BALANCE:
                // 余额支付不需要外部链接
                response.setPaymentUrl(null);
                response.setQrCode(null);
                break;
        }
    }
    
    /**
     * 生成交易ID
     */
    private String generateTransactionId() {
        return "PAY_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * 生成退款交易ID
     */
    private String generateRefundTransactionId() {
        return "REFUND_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * 调用第三方退款接口（模拟）
     */
    private boolean callThirdPartyRefund(Payments payment, RefundRequestDTO requestDTO) {
        // 这里应该调用具体的第三方支付平台退款接口
        // 不同的支付方式有不同的退款接口
        // 这里简化处理，直接返回成功
        log.info("调用第三方退款接口：支付ID: {}, 退款金额: {}", payment.getPaymentId(), requestDTO.getRefundAmount());
        return true;
    }
}