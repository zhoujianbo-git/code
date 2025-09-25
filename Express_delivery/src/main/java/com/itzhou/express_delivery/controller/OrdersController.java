package com.itzhou.express_delivery.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.service.OrdersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "订单相关API")
public class OrdersController {

    private final OrdersService ordersService;

    @PostMapping
    @Operation(summary = "创建订单", description = "创建新的代取订单")
    public Result<OrderResponseDTO> createOrder(
            @Valid @RequestBody OrderCreateDTO orderCreateDTO) {
        OrderResponseDTO result = ordersService.createOrder(orderCreateDTO);
        return Result.created("订单创建成功", result);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "获取订单详情", description = "根据订单ID获取订单详细信息")
    public Result<OrderResponseDTO> getOrderById(
            @Parameter(description = "订单ID", example = "1")
            @PathVariable Integer orderId) {
        OrderResponseDTO result = ordersService.getOrderById(orderId);
        return Result.success(result);
    }

    @GetMapping
    @Operation(summary = "获取订单列表", description = "分页查询订单列表，支持多种筛选条件")
    public Result<Page<OrderResponseDTO>> getOrderList(
            @Valid OrderQueryDTO queryDTO) {
        Page<OrderResponseDTO> result = ordersService.getOrderList(queryDTO);
        return Result.success(result);
    }

    @PutMapping("/{orderId}/status")
    @Operation(summary = "更新订单状态", description = "更新指定订单的状态")
    public Result<OrderResponseDTO> updateOrderStatus(
            @Parameter(description = "订单ID", example = "1")
            @PathVariable Integer orderId,
            @Valid @RequestBody OrderUpdateStatusDTO statusDTO) {
        OrderResponseDTO result = ordersService.updateOrderStatus(orderId, statusDTO);
        return Result.success("订单状态更新成功", result);
    }

    @PutMapping("/{orderId}/cancel")
    @Operation(summary = "取消订单", description = "取消指定的订单")
    public Result<OrderResponseDTO> cancelOrder(
            @Parameter(description = "订单ID", example = "1")
            @PathVariable Integer orderId) {
        OrderResponseDTO result = ordersService.cancelOrder(orderId);
        return Result.success("订单取消成功", result);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "按状态查询订单", description = "根据订单状态分页查询订单")
    public Result<Page<OrderResponseDTO>> getOrdersByStatus(
            @Parameter(description = "订单状态", example = "PENDING")
            @PathVariable @NotBlank String status,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页数量", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) Integer size) {
        Page<OrderResponseDTO> result = ordersService.getOrdersByStatus(status, page, size);
        return Result.success(result);
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "按用户查询订单", description = "根据客户ID分页查询订单")
    public Result<Page<OrderResponseDTO>> getOrdersByCustomer(
            @Parameter(description = "客户ID", example = "1")
            @PathVariable @Positive Integer customerId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页数量", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) Integer size) {
        Page<OrderResponseDTO> result = ordersService.getOrdersByCustomer(customerId, page, size);
        return Result.success(result);
    }

    @GetMapping("/courier/{courierId}")
    @Operation(summary = "按代取员查询订单", description = "根据代取员ID分页查询订单")
    public Result<Page<OrderResponseDTO>> getOrdersByCourier(
            @Parameter(description = "代取员ID", example = "1")
            @PathVariable @Positive Integer courierId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页数量", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) Integer size) {
        Page<OrderResponseDTO> result = ordersService.getOrdersByCourier(courierId, page, size);
        return Result.success(result);
    }

    @GetMapping("/time-range")
    @Operation(summary = "按时间范围查询订单", description = "根据时间范围分页查询订单")
    public Result<Page<OrderResponseDTO>> getOrdersByTimeRange(
            @Parameter(description = "开始时间", example = "2024-01-01 00:00:00")
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @Parameter(description = "结束时间", example = "2024-12-31 23:59:59")
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页数量", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) Integer size) {
        Page<OrderResponseDTO> result = ordersService.getOrdersByTimeRange(startTime, endTime, page, size);
        return Result.success(result);
    }

    @GetMapping("/search")
    @Operation(summary = "搜索订单", description = "根据关键词搜索订单（支持描述、取件码等）")
    public Result<Page<OrderResponseDTO>> searchOrders(
            @Parameter(description = "搜索关键词", example = "文件")
            @RequestParam @NotBlank String keyword,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") @Min(1) Integer page,
            @Parameter(description = "每页数量", example = "10")
            @RequestParam(defaultValue = "10") @Min(1) Integer size) {
        Page<OrderResponseDTO> result = ordersService.searchOrders(keyword, page, size);
        return Result.success(result);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取订单统计信息", description = "获取全部或指定用户的订单统计信息")
    public Result<OrderStatisticsDTO> getOrderStatistics(
            @Parameter(description = "客户ID（可选，不传则统计全部）", example = "1")
            @RequestParam(required = false) @Positive Integer customerId) {
        OrderStatisticsDTO result = ordersService.getOrderStatistics(customerId);
        return Result.success(result);
    }
}