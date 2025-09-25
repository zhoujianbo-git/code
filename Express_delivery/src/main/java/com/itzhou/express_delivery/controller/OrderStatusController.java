package com.itzhou.express_delivery.controller;

import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.dto.OrderResponseDTO;
import com.itzhou.express_delivery.service.OrderStatusManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单状态管理控制器
 * @author 32584
 * @description 提供订单状态流转相关的API接口
 */
@Tag(name = "订单状态管理", description = "订单状态流转控制API")
@RestController
@RequestMapping("/api/order-status")
@RequiredArgsConstructor
public class OrderStatusController {

    private final OrderStatusManagementService orderStatusManagementService;

    @Operation(summary = "接受订单", description = "快递员接受订单")
    @PostMapping("/{orderId}/accept")
    public Result<OrderResponseDTO> acceptOrder(
            @Parameter(description = "订单ID") @PathVariable Integer orderId,
            @Parameter(description = "快递员ID") @RequestParam Integer courierId) {
        OrderResponseDTO result = orderStatusManagementService.acceptOrder(orderId, courierId);
        return Result.success(result);
    }

    @Operation(summary = "开始配送", description = "快递员开始配送订单")
    @PostMapping("/{orderId}/start-delivery")
    public Result<OrderResponseDTO> startDelivery(
            @Parameter(description = "订单ID") @PathVariable Integer orderId,
            @Parameter(description = "快递员ID") @RequestParam Integer courierId) {
        OrderResponseDTO result = orderStatusManagementService.startDelivery(orderId, courierId);
        return Result.success(result);
    }

    @Operation(summary = "完成订单", description = "完成订单配送")
    @PostMapping("/{orderId}/complete")
    public Result<OrderResponseDTO> completeOrder(
            @Parameter(description = "订单ID") @PathVariable Integer orderId,
            @Parameter(description = "快递员ID") @RequestParam Integer courierId,
            @Parameter(description = "确认码") @RequestParam String confirmationCode) {
        OrderResponseDTO result = orderStatusManagementService.completeOrder(orderId, courierId, confirmationCode);
        return Result.success(result);
    }

    @Operation(summary = "取消订单", description = "取消订单")
    @PostMapping("/{orderId}/cancel")
    public Result<OrderResponseDTO> cancelOrder(
            @Parameter(description = "订单ID") @PathVariable Integer orderId,
            @Parameter(description = "取消原因") @RequestParam String reason) {
        OrderResponseDTO result = orderStatusManagementService.cancelOrder(orderId, reason);
        return Result.success(result);
    }

    @Operation(summary = "验证状态转换", description = "验证订单状态是否可以转换")
    @GetMapping("/{orderId}/validate-transition")
    public Result<Boolean> validateStatusTransition(
            @Parameter(description = "订单ID") @PathVariable Integer orderId,
            @Parameter(description = "目标状态") @RequestParam String targetStatus) {
        boolean isValid = orderStatusManagementService.validateStatusTransition(orderId, targetStatus);
        return Result.success(isValid);
    }

    @Operation(summary = "获取订单历史", description = "获取订单状态变更历史")
    @GetMapping("/{orderId}/history")
    public Result<List<String>> getOrderHistory(
            @Parameter(description = "订单ID") @PathVariable Integer orderId) {
        List<String> history = orderStatusManagementService.getOrderHistory(orderId);
        return Result.success(history);
    }

    @Operation(summary = "手动处理超时订单", description = "手动触发超时订单处理")
    @PostMapping("/handle-timeout")
    public Result<Integer> handleTimeoutOrders() {
        int processedCount = orderStatusManagementService.handleTimeoutOrders();
        return Result.success(processedCount);
    }
}