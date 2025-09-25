package com.itzhou.express_delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.service.OrdersService;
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
 * 接单管理控制器
 */
@Tag(name = "接单管理", description = "代取员接单相关API")
@RestController
@RequestMapping("/api/v1/order-acceptance")
@RequiredArgsConstructor
@Validated
public class OrderAcceptanceController {

    private final OrdersService ordersService;

    @Operation(summary = "获取可接订单列表", description = "代取员查看可接的订单列表")
    @GetMapping("/available")
    public Result<Page<OrderResponseDTO>> getAvailableOrders(
            @Valid AvailableOrderQueryDTO queryDTO) {
        Page<OrderResponseDTO> orders = ordersService.getAvailableOrders(queryDTO);
        return Result.success(orders);
    }

    @Operation(summary = "代取员接单", description = "代取员接受指定订单")
    @PostMapping("/orders/{orderId}/accept")
    public Result<OrderResponseDTO> acceptOrder(
            @Parameter(description = "订单ID", required = true)
            @PathVariable @NotNull @Positive Integer orderId,
            @Valid @RequestBody OrderAcceptDTO acceptDTO) {
        OrderResponseDTO order = ordersService.acceptOrderByCourier(orderId, acceptDTO);
        return Result.success(order);
    }

    @Operation(summary = "获取代取员已接订单列表", description = "查看代取员已接受的订单列表")
    @GetMapping("/couriers/{courierId}/orders")
    public Result<Page<OrderResponseDTO>> getCourierOrders(
            @Parameter(description = "代取员ID", required = true)
            @PathVariable @NotNull @Positive Integer courierId,
            @Valid CourierOrderQueryDTO queryDTO) {
        Page<OrderResponseDTO> orders = ordersService.getCourierOrders(courierId, queryDTO);
        return Result.success(orders);
    }

    @Operation(summary = "取消接单", description = "代取员取消已接受的订单")
    @DeleteMapping("/orders/{orderId}/cancel")
    public Result<OrderResponseDTO> cancelAcceptance(
            @Parameter(description = "订单ID", required = true)
            @PathVariable @NotNull @Positive Integer orderId,
            @Parameter(description = "代取员ID", required = true)
            @RequestParam @NotNull @Positive Integer courierId,
            @Parameter(description = "取消原因")
            @RequestParam(required = false) String reason) {
        OrderResponseDTO order = ordersService.cancelAcceptance(orderId, courierId, reason);
        return Result.success(order);
    }

    @Operation(summary = "获取接单历史记录", description = "查看接单历史记录，支持多种筛选条件")
    @GetMapping("/history")
    public Result<Page<AcceptanceHistoryDTO>> getAcceptanceHistory(
            @Valid AcceptanceHistoryQueryDTO queryDTO) {
        Page<AcceptanceHistoryDTO> history = ordersService.getAcceptanceHistory(queryDTO);
        return Result.success(history);
    }

    @Operation(summary = "获取代取员工作统计", description = "查看代取员工作统计信息，支持多种统计类型和筛选条件")
    @GetMapping("/courier-stats")
    public Result<Page<CourierWorkStatsDTO>> getCourierWorkStats(
            @Valid CourierStatsQueryDTO queryDTO) {
        Page<CourierWorkStatsDTO> stats = ordersService.getCourierWorkStats(queryDTO);
        return Result.success(stats);
    }

    @Operation(summary = "获取单个代取员工作统计", description = "获取指定代取员的详细工作统计信息")
    @GetMapping("/couriers/{courierId}/stats")
    public Result<CourierWorkStatsDTO> getCourierWorkStatsByCourier(
            @Parameter(description = "代取员ID", required = true)
            @PathVariable @NotNull @Positive Integer courierId,
            @Parameter(description = "统计类型", example = "MONTHLY")
            @RequestParam(defaultValue = "MONTHLY") String statsType,
            @Parameter(description = "开始时间", example = "2024-01-01 00:00:00")
            @RequestParam(required = false) String startTime,
            @Parameter(description = "结束时间", example = "2024-01-31 23:59:59")
            @RequestParam(required = false) String endTime) {
        CourierWorkStatsDTO stats = ordersService.getCourierWorkStatsByCourier(courierId, statsType, startTime, endTime);
        return Result.success(stats);
    }
}