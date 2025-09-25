package com.itzhou.express_delivery.controller;

import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 支付控制器
 * @author 32584
 */
@Tag(name = "支付管理", description = "支付相关API")
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Validated
public class PaymentController {
    
    private final PaymentService paymentService;
    
    @Operation(summary = "创建支付订单", description = "为指定订单创建支付订单")
    @PostMapping("/orders")
    public Result<PaymentOrderResponseDTO> createPaymentOrder(
            @Valid @RequestBody PaymentOrderRequestDTO requestDTO) {
        PaymentOrderResponseDTO response = paymentService.createPaymentOrder(requestDTO);
        return Result.success(response);
    }
    
    @Operation(summary = "查询支付状态", description = "根据支付ID查询支付状态")
    @GetMapping("/{paymentId}/status")
    public Result<PaymentStatusDTO> getPaymentStatus(
            @Parameter(description = "支付ID", required = true)
            @PathVariable @NotNull @Positive Integer paymentId) {
        PaymentStatusDTO status = paymentService.getPaymentStatus(paymentId);
        return Result.success(status);
    }
    
    @Operation(summary = "根据订单ID查询支付状态", description = "根据订单ID查询最新的支付状态")
    @GetMapping("/orders/{orderId}/status")
    public Result<PaymentStatusDTO> getPaymentStatusByOrderId(
            @Parameter(description = "订单ID", required = true)
            @PathVariable @NotNull @Positive Integer orderId) {
        PaymentStatusDTO status = paymentService.getPaymentStatusByOrderId(orderId);
        return Result.success(status);
    }
    
    @Operation(summary = "支付回调处理", description = "处理第三方支付平台的回调通知")
    @PostMapping("/callback/{transactionId}")
    public Result<String> handlePaymentCallback(
            @Parameter(description = "第三方交易ID", required = true)
            @PathVariable @NotNull String transactionId,
            @RequestBody PaymentCallbackDTO callbackDTO) {
        boolean success = paymentService.handlePaymentCallback(transactionId, callbackDTO);
        if (success) {
            return Result.success("回调处理成功");
        } else {
            return Result.error("回调处理失败");
        }
    }
    
    @Operation(summary = "申请退款", description = "为指定支付订单申请退款")
    @PostMapping("/refunds")
    public Result<RefundResponseDTO> processRefund(
            @Valid @RequestBody RefundRequestDTO requestDTO) {
        RefundResponseDTO response = paymentService.processRefund(requestDTO);
        return Result.success(response);
    }
    
    @Operation(summary = "支付宝回调", description = "支付宝支付回调接口")
    @PostMapping("/callback/alipay")
    public String alipayCallback(@RequestBody String notifyData) {
        // 这里应该解析支付宝的回调数据并调用通用回调处理方法
        // 简化处理，实际项目中需要根据支付宝的回调格式进行解析
        try {
            // 解析回调数据，构建PaymentCallbackDTO
            // PaymentCallbackDTO callbackDTO = parseAlipayCallback(notifyData);
            // String transactionId = extractTransactionId(notifyData);
            // boolean success = paymentService.handlePaymentCallback(transactionId, callbackDTO);
            
            // 支付宝要求返回"success"表示处理成功
            return "success";
        } catch (Exception e) {
            return "fail";
        }
    }
    
    @Operation(summary = "微信支付回调", description = "微信支付回调接口")
    @PostMapping("/callback/wechat")
    public String wechatCallback(@RequestBody String notifyData) {
        // 这里应该解析微信支付的回调数据并调用通用回调处理方法
        // 简化处理，实际项目中需要根据微信支付的回调格式进行解析
        try {
            // 解析回调数据，构建PaymentCallbackDTO
            // PaymentCallbackDTO callbackDTO = parseWechatCallback(notifyData);
            // String transactionId = extractTransactionId(notifyData);
            // boolean success = paymentService.handlePaymentCallback(transactionId, callbackDTO);
            
            // 微信支付要求返回特定的XML格式表示处理成功
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        } catch (Exception e) {
            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[ERROR]]></return_msg></xml>";
        }
    }
}