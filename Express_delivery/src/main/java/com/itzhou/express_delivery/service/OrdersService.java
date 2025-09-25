package com.itzhou.express_delivery.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.entity.Orders;

import java.time.LocalDateTime;

/**
 * 订单服务接口
 * @author 32584
 * @description 针对表【orders】的数据库操作Service
 * @createDate 2025-09-24 10:43:26
 */
public interface OrdersService extends IService<Orders> {

    /**
     * 创建订单
     * @param orderCreateDTO 订单创建DTO
     * @return 订单响应DTO
     */
    OrderResponseDTO createOrder(OrderCreateDTO orderCreateDTO);

    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @return 订单响应DTO
     */
    OrderResponseDTO getOrderById(Integer orderId);

    /**
     * 分页查询订单列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    Page<OrderResponseDTO> getOrderList(OrderQueryDTO queryDTO);

    /**
     * 更新订单状态
     * @param orderId 订单ID
     * @param statusDTO 状态更新DTO
     * @return 订单响应DTO
     */
    OrderResponseDTO updateOrderStatus(Integer orderId, OrderUpdateStatusDTO statusDTO);

    /**
     * 取消订单
     * @param orderId 订单ID
     * @return 订单响应DTO
     */
    OrderResponseDTO cancelOrder(Integer orderId);

    /**
     * 按状态查询订单
     * @param status 订单状态
     * @param page 页码
     * @param size 每页数量
     * @return 分页结果
     */
    Page<OrderResponseDTO> getOrdersByStatus(String status, Integer page, Integer size);

    /**
     * 按用户查询订单
     * @param customerId 客户ID
     * @param page 页码
     * @param size 每页数量
     * @return 分页结果
     */
    Page<OrderResponseDTO> getOrdersByCustomer(Integer customerId, Integer page, Integer size);

    /**
     * 按代取员查询订单
     * @param courierId 代取员ID
     * @param page 页码
     * @param size 每页数量
     * @return 分页结果
     */
    Page<OrderResponseDTO> getOrdersByCourier(Integer courierId, Integer page, Integer size);

    /**
     * 按时间范围查询订单
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param page 页码
     * @param size 每页数量
     * @return 分页结果
     */
    Page<OrderResponseDTO> getOrdersByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Integer page, Integer size);

    /**
     * 搜索订单
     * @param keyword 搜索关键词
     * @param page 页码
     * @param size 每页数量
     * @return 分页结果
     */
    Page<OrderResponseDTO> searchOrders(String keyword, Integer page, Integer size);

    /**
     * 获取订单统计信息
     * @param customerId 客户ID，为null时获取全部统计
     * @return 订单统计DTO
     */
    OrderStatisticsDTO getOrderStatistics(Integer customerId);

    /**
     * 构建订单响应DTO
     * @param order 订单实体
     * @return 订单响应DTO
     */
    OrderResponseDTO buildOrderResponseDTO(Orders order);

    /**
     * 获取可接订单列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    Page<OrderResponseDTO> getAvailableOrders(AvailableOrderQueryDTO queryDTO);

    /**
     * 代取员接单
     * @param orderId 订单ID
     * @param acceptDTO 接单请求DTO
     * @return 订单响应DTO
     */
    OrderResponseDTO acceptOrderByCourier(Integer orderId, OrderAcceptDTO acceptDTO);

    /**
     * 获取代取员已接订单列表
     * @param courierId 代取员ID
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    Page<OrderResponseDTO> getCourierOrders(Integer courierId, CourierOrderQueryDTO queryDTO);

    /**
     * 取消接单
     * @param orderId 订单ID
     * @param courierId 代取员ID
     * @param reason 取消原因
     * @return 订单响应DTO
     */
    OrderResponseDTO cancelAcceptance(Integer orderId, Integer courierId, String reason);

    /**
     * 获取接单历史记录
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    Page<AcceptanceHistoryDTO> getAcceptanceHistory(AcceptanceHistoryQueryDTO queryDTO);

    /**
     * 获取代取员工作统计
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    Page<CourierWorkStatsDTO> getCourierWorkStats(CourierStatsQueryDTO queryDTO);

    /**
     * 获取单个代取员工作统计
     * @param courierId 代取员ID
     * @param statsType 统计类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 代取员工作统计DTO
     */
    CourierWorkStatsDTO getCourierWorkStatsByCourier(Integer courierId, String statsType, String startTime, String endTime);
}
