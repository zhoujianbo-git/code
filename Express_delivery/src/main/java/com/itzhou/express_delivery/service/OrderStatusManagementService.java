package com.itzhou.express_delivery.service;

import com.itzhou.express_delivery.dto.OrderResponseDTO;
import com.itzhou.express_delivery.entity.Orders;
import com.itzhou.express_delivery.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单状态管理服务接口
 */
public interface OrderStatusManagementService {

    /**
     * 验证订单状态转换是否合法
     * @param currentStatus 当前状态
     * @param targetStatus 目标状态
     * @param orderId 订单ID
     * @return 是否可以转换
     */
    boolean validateStatusTransition(OrderStatus currentStatus, OrderStatus targetStatus, Integer orderId);

    /**
     * 执行订单状态转换
     * @param orderId 订单ID
     * @param targetStatus 目标状态
     * @param operatorId 操作员ID
     * @param reason 转换原因
     * @return 更新后的订单信息
     */
    OrderResponseDTO executeStatusTransition(Integer orderId, OrderStatus targetStatus, Integer operatorId, String reason);

    /**
     * 自动接单（代取员接单）
     * @param orderId 订单ID
     * @param courierId 代取员ID
     * @return 更新后的订单信息
     */
    OrderResponseDTO acceptOrder(Integer orderId, Integer courierId);

    /**
     * 开始配送
     * @param orderId 订单ID
     * @param courierId 代取员ID
     * @return 更新后的订单信息
     */
    OrderResponseDTO startDelivery(Integer orderId, Integer courierId);

    /**
     * 确认订单完成
     * @param orderId 订单ID
     * @param customerId 客户ID（用于验证权限）
     * @param confirmationCode 确认码（可选）
     * @return 更新后的订单信息
     */
    OrderResponseDTO confirmCompletion(Integer orderId, Integer customerId, String confirmationCode);

    /**
     * 取消订单
     * @param orderId 订单ID
     * @param operatorId 操作员ID
     * @param reason 取消原因
     * @return 更新后的订单信息
     */
    OrderResponseDTO cancelOrder(Integer orderId, Integer operatorId, String reason);

    /**
     * 处理超时订单（使用默认超时时间）
     * @return 处理的订单数量
     */
    int handleTimeoutOrders();

    /**
     * 处理超时订单
     * @param timeoutMinutes 超时分钟数
     * @return 处理的订单数量
     */
    int handleTimeoutOrders(int timeoutMinutes);

    /**
     * 获取超时订单列表
     * @param timeoutMinutes 超时分钟数
     * @return 超时订单列表
     */
    List<Orders> getTimeoutOrders(int timeoutMinutes);

    /**
     * 检查订单是否可以被指定用户操作
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param requiredStatus 要求的订单状态
     * @return 是否可以操作
     */
    boolean canUserOperateOrder(Integer orderId, Integer userId, OrderStatus requiredStatus);

    /**
     * 获取订单状态历史记录
     * @param orderId 订单ID
     * @return 状态变更历史
     */
    List<String> getOrderStatusHistory(Integer orderId);

    /**
     * 批量处理订单状态
     * @param orderIds 订单ID列表
     * @param targetStatus 目标状态
     * @param operatorId 操作员ID
     * @return 处理成功的订单数量
     */
    int batchUpdateOrderStatus(List<Integer> orderIds, OrderStatus targetStatus, Integer operatorId);

    /**
     * 验证订单状态转换是否合法（简化版本）
     * @param orderId 订单ID
     * @param targetStatus 目标状态字符串
     * @return 是否可以转换
     */
    boolean validateStatusTransition(Integer orderId, String targetStatus);

    /**
     * 完成订单（快递员操作）
     * @param orderId 订单ID
     * @param courierId 快递员ID
     * @param confirmationCode 确认码
     * @return 更新后的订单信息
     */
    OrderResponseDTO completeOrder(Integer orderId, Integer courierId, String confirmationCode);

    /**
     * 取消订单（简化版本）
     * @param orderId 订单ID
     * @param reason 取消原因
     * @return 更新后的订单信息
     */
    OrderResponseDTO cancelOrder(Integer orderId, String reason);

    /**
     * 获取订单历史记录
     * @param orderId 订单ID
     * @return 历史记录列表
     */
    List<String> getOrderHistory(Integer orderId);
}