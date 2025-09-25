package com.itzhou.express_delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itzhou.express_delivery.dto.OrderResponseDTO;
import com.itzhou.express_delivery.entity.Orders;
import com.itzhou.express_delivery.enums.OrderStatus;
import com.itzhou.express_delivery.exception.BusinessException;
import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.service.OrderStatusManagementService;
import com.itzhou.express_delivery.service.OrdersService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单状态管理服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderStatusManagementServiceImpl implements OrderStatusManagementService {

    private final OrdersService ordersService;

    @Override
    public boolean validateStatusTransition(OrderStatus currentStatus, OrderStatus targetStatus, Integer orderId) {
        // 基础状态转换验证
        if (!currentStatus.canTransitionTo(targetStatus)) {
            log.warn("订单 {} 状态转换不合法: {} -> {}", orderId, currentStatus, targetStatus);
            return false;
        }

        // 额外的业务规则验证
        switch (targetStatus) {
            case ACCEPTED:
                // 接单时需要验证是否已有代取员
                return validateAcceptOrder(orderId);
            case IN_DELIVERY:
                // 开始配送时需要验证代取员权限
                return validateStartDelivery(orderId);
            case COMPLETED:
                // 完成订单时需要验证配送状态
                return validateCompleteOrder(orderId);
            case CANCELLED:
                // 取消订单时需要验证时间限制
                return validateCancelOrder(orderId);
            default:
                return true;
        }
    }

    @Override
    @Transactional
    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponseDTO executeStatusTransition(Integer orderId, OrderStatus targetStatus, Integer operatorId, String reason) {
        Orders order = ordersService.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());

        // 验证状态转换
        if (!validateStatusTransition(currentStatus, targetStatus, orderId)) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_TRANSITION_INVALID);
        }

        // 执行状态转换
        order.setStatus(targetStatus.getCode());
        order.setUpdatedAt(LocalDateTime.now());

        // 根据目标状态设置特定字段
        switch (targetStatus) {
            case COMPLETED:
                order.setCompletedAt(LocalDateTime.now());
                break;
            case CANCELLED:
                // 可以在这里记录取消原因
                log.info("订单 {} 被取消，原因: {}, 操作员: {}", orderId, reason, operatorId);
                break;
        }

        if (!ordersService.updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }

        // 记录状态变更日志
        logStatusChange(orderId, currentStatus, targetStatus, operatorId, reason);

        return ordersService.buildOrderResponseDTO(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO acceptOrder(Integer orderId, Integer courierId) {
        Orders order = ordersService.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        if (currentStatus != OrderStatus.PENDING) {
            throw new BusinessException(ErrorCode.ORDER_ALREADY_ACCEPTED);
        }

        // 设置代取员并更新状态
        order.setCourierId(courierId);
        order.setStatus(OrderStatus.ACCEPTED.getCode());
        order.setUpdatedAt(LocalDateTime.now());

        if (!ordersService.updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }

        log.info("订单 {} 被代取员 {} 接单", orderId, courierId);
        return ordersService.buildOrderResponseDTO(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO startDelivery(Integer orderId, Integer courierId) {
        Orders order = ordersService.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        if (currentStatus != OrderStatus.ACCEPTED) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }

        // 验证代取员权限
        if (!order.getCourierId().equals(courierId)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        order.setStatus(OrderStatus.IN_DELIVERY.getCode());
        order.setUpdatedAt(LocalDateTime.now());

        if (!ordersService.updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }

        log.info("订单 {} 开始配送，代取员: {}", orderId, courierId);
        return ordersService.buildOrderResponseDTO(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO confirmCompletion(Integer orderId, Integer customerId, String confirmationCode) {
        Orders order = ordersService.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        if (currentStatus != OrderStatus.IN_DELIVERY) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }

        // 验证客户权限
        if (!order.getCustomerId().equals(customerId)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        // 可选：验证确认码
        if (confirmationCode != null && !confirmationCode.isEmpty()) {
            if (!validateConfirmationCode(orderId, confirmationCode)) {
                throw new BusinessException(ErrorCode.INVALID_CONFIRMATION_CODE);
            }
        }

        order.setStatus(OrderStatus.COMPLETED.getCode());
        order.setCompletedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        if (!ordersService.updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }

        log.info("订单 {} 确认完成，客户: {}", orderId, customerId);
        return ordersService.buildOrderResponseDTO(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO cancelOrder(Integer orderId, Integer operatorId, String reason) {
        return executeStatusTransition(orderId, OrderStatus.CANCELLED, operatorId, reason);
    }

    @Override
    @Transactional
    public int handleTimeoutOrders() {
        // 默认超时时间：待接单30分钟，已接单120分钟
        return handleTimeoutOrders(30);
    }

    @Override
    @Transactional
    public int handleTimeoutOrders(int timeoutMinutes) {
        List<Orders> timeoutOrders = getTimeoutOrders(timeoutMinutes);
        
        int processedCount = 0;
        for (Orders order : timeoutOrders) {
            try {
                OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
                
                // 根据当前状态决定超时处理策略
                switch (currentStatus) {
                    case PENDING:
                        // 待接单超时 -> 自动取消
                        executeStatusTransition(order.getOrderId(), OrderStatus.CANCELLED, 
                                null, "系统自动取消：超时未接单");
                        processedCount++;
                        break;
                    case ACCEPTED:
                        // 已接单但未开始配送超时 -> 重新发布或取消
                        executeStatusTransition(order.getOrderId(), OrderStatus.PENDING, 
                                null, "系统自动重新发布：代取员超时未开始配送");
                        // 清除代取员信息
                        order.setCourierId(null);
                        ordersService.updateById(order);
                        processedCount++;
                        break;
                    case IN_DELIVERY:
                        // 配送中超时 -> 发送提醒，不自动处理
                        log.warn("订单 {} 配送超时，需要人工处理", order.getOrderId());
                        break;
                }
            } catch (Exception e) {
                log.error("处理超时订单 {} 失败: {}", order.getOrderId(), e.getMessage());
            }
        }
        
        log.info("处理超时订单完成，共处理 {} 个订单", processedCount);
        return processedCount;
    }

    @Override
    public List<Orders> getTimeoutOrders(int timeoutMinutes) {
        LocalDateTime timeoutThreshold = LocalDateTime.now().minusMinutes(timeoutMinutes);
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Orders::getStatus, OrderStatus.PENDING.getCode(), 
                   OrderStatus.ACCEPTED.getCode(), OrderStatus.IN_DELIVERY.getCode())
               .lt(Orders::getUpdatedAt, timeoutThreshold);
        
        return ordersService.list(wrapper);
    }

    @Override
    public boolean canUserOperateOrder(Integer orderId, Integer userId, OrderStatus requiredStatus) {
        Orders order = ordersService.getById(orderId);
        if (order == null) {
            return false;
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        if (currentStatus != requiredStatus) {
            return false;
        }

        // 根据操作类型验证用户权限
        switch (requiredStatus) {
            case PENDING:
                // 任何代取员都可以接单
                return true;
            case ACCEPTED:
            case IN_DELIVERY:
                // 只有分配的代取员可以操作
                return order.getCourierId() != null && order.getCourierId().equals(userId);
            case COMPLETED:
                // 只有订单客户可以确认完成
                return order.getCustomerId().equals(userId);
            default:
                return false;
        }
    }

    @Override
    public List<String> getOrderStatusHistory(Integer orderId) {
        // 这里可以实现状态变更历史记录功能
        // 目前返回简单的状态信息
        Orders order = ordersService.getById(orderId);
        List<String> history = new ArrayList<>();
        
        if (order != null) {
            history.add("创建时间: " + order.getCreatedAt());
            history.add("当前状态: " + OrderStatus.fromCode(order.getStatus()).getDescription());
            history.add("最后更新: " + order.getUpdatedAt());
            
            if (order.getCompletedAt() != null) {
                history.add("完成时间: " + order.getCompletedAt());
            }
        }
        
        return history;
    }

    @Override
    @Transactional
    public int batchUpdateOrderStatus(List<Integer> orderIds, OrderStatus targetStatus, Integer operatorId) {
        int successCount = 0;
        
        for (Integer orderId : orderIds) {
            try {
                executeStatusTransition(orderId, targetStatus, operatorId, "批量操作");
                successCount++;
            } catch (Exception e) {
                log.error("批量更新订单 {} 状态失败: {}", orderId, e.getMessage());
            }
        }
        
        log.info("批量更新订单状态完成，成功: {}/{}", successCount, orderIds.size());
        return successCount;
    }

    // 私有辅助方法

    private boolean validateAcceptOrder(Integer orderId) {
        Orders order = ordersService.getById(orderId);
        return order != null && order.getCourierId() == null;
    }

    private boolean validateStartDelivery(Integer orderId) {
        Orders order = ordersService.getById(orderId);
        return order != null && order.getCourierId() != null;
    }

    private boolean validateCompleteOrder(Integer orderId) {
        Orders order = ordersService.getById(orderId);
        return order != null && OrderStatus.fromCode(order.getStatus()) == OrderStatus.IN_DELIVERY;
    }

    private boolean validateCancelOrder(Integer orderId) {
        Orders order = ordersService.getById(orderId);
        if (order == null) {
            return false;
        }
        
        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        // 只有待接单和已接单状态可以取消
        return currentStatus == OrderStatus.PENDING || currentStatus == OrderStatus.ACCEPTED;
    }

    private boolean validateConfirmationCode(Integer orderId, String confirmationCode) {
        // 这里可以实现确认码验证逻辑
        // 例如：验证取件码是否匹配
        Orders order = ordersService.getById(orderId);
        return order != null && order.getPickupCode().equals(confirmationCode);
    }

    private void logStatusChange(Integer orderId, OrderStatus fromStatus, OrderStatus toStatus, 
                                Integer operatorId, String reason) {
        log.info("订单状态变更 - 订单ID: {}, 从: {} 到: {}, 操作员: {}, 原因: {}", 
                orderId, fromStatus.getDescription(), toStatus.getDescription(), operatorId, reason);
    }

    @Override
    public boolean validateStatusTransition(Integer orderId, String targetStatus) {
        Orders order = ordersService.getById(orderId);
        if (order == null) {
            return false;
        }

        try {
            OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
            OrderStatus targetOrderStatus = OrderStatus.valueOf(targetStatus.toUpperCase());
            return validateStatusTransition(currentStatus, targetOrderStatus, orderId);
        } catch (IllegalArgumentException e) {
            log.warn("无效的订单状态: {}", targetStatus);
            return false;
        }
    }

    @Override
    @Transactional
    public OrderResponseDTO completeOrder(Integer orderId, Integer courierId, String confirmationCode) {
        Orders order = ordersService.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        if (currentStatus != OrderStatus.IN_DELIVERY) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }

        // 验证快递员权限
        if (!order.getCourierId().equals(courierId)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        // 验证确认码
        if (confirmationCode != null && !confirmationCode.isEmpty()) {
            if (!validateConfirmationCode(orderId, confirmationCode)) {
                throw new BusinessException(ErrorCode.INVALID_CONFIRMATION_CODE);
            }
        }

        order.setStatus(OrderStatus.COMPLETED.getCode());
        order.setCompletedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        if (!ordersService.updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }

        log.info("订单 {} 完成配送，快递员: {}", orderId, courierId);
        return ordersService.buildOrderResponseDTO(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO cancelOrder(Integer orderId, String reason) {
        return cancelOrder(orderId, null, reason);
    }

    @Override
    public List<String> getOrderHistory(Integer orderId) {
        return getOrderStatusHistory(orderId);
    }
}