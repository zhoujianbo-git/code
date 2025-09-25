package com.itzhou.express_delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.entity.*;
import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.enums.OrderStatus;
import com.itzhou.express_delivery.exception.BusinessException;
import com.itzhou.express_delivery.mapper.AddressesMapper;
import com.itzhou.express_delivery.mapper.ItemTypesMapper;
import com.itzhou.express_delivery.mapper.OrdersMapper;
import com.itzhou.express_delivery.mapper.UsersMapper;
import com.itzhou.express_delivery.service.OrdersService;
import com.itzhou.express_delivery.util.UserContextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/**
 * 订单服务实现类
 * @author 32584
 * @description 针对表【orders】的数据库操作Service实现
 * @createDate 2025-09-24 10:43:26
 */
@Service
@RequiredArgsConstructor
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders>
    implements OrdersService {

    private final UsersMapper usersMapper;
    private final AddressesMapper addressesMapper;
    private final ItemTypesMapper itemTypesMapper;

    @Override
    @Transactional
    public OrderResponseDTO createOrder(OrderCreateDTO orderCreateDTO) {
        // 验证快递类型是否存在
        ItemTypes itemType = itemTypesMapper.selectById(orderCreateDTO.getTypeId());
//        if (itemType == null) {
//            throw new BusinessException(ErrorCode.ORDER_TYPE_NOT_FOUND);
//        }

        // 验证配送地址是否存在
        Addresses address = addressesMapper.selectById(orderCreateDTO.getDeliveryAddressId());
        if (address == null) {
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        }

        // 创建订单
        Orders order = new Orders();
        BeanUtils.copyProperties(orderCreateDTO, order);
        // 从当前登录用户获取customerId
        order.setCustomerId(UserContextUtil.getCurrentUserIdAsInteger());
        order.setStatus(OrderStatus.PENDING.getCode());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        // 保存订单
        if (!save(order)) {
            throw new BusinessException(ErrorCode.ORDER_CREATE_FAILED);
        }

        return buildOrderResponseDTO(order);
    }

    @Override
    @Cacheable(value = "orders", key = "#orderId", unless = "#result == null")
    public OrderResponseDTO getOrderById(Integer orderId) {
        Orders order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return buildOrderResponseDTO(order);
    }

    @Override
    public Page<OrderResponseDTO> getOrderList(OrderQueryDTO queryDTO) {
        Page<Orders> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        
        // 基础查询条件
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Orders::getStatus, queryDTO.getStatus());
        }
        if (queryDTO.getCustomerId() != null) {
            wrapper.eq(Orders::getCustomerId, queryDTO.getCustomerId());
        }
        if (queryDTO.getCourierId() != null) {
            wrapper.eq(Orders::getCourierId, queryDTO.getCourierId());
        }
        if (queryDTO.getTypeId() != null) {
            wrapper.eq(Orders::getTypeId, queryDTO.getTypeId());
        }
        
        // 时间范围查询
        if (queryDTO.getStartTime() != null) {
            wrapper.ge(Orders::getCreatedAt, queryDTO.getStartTime());
        }
        if (queryDTO.getEndTime() != null) {
            wrapper.le(Orders::getCreatedAt, queryDTO.getEndTime());
        }
        
        // 搜索功能
        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().trim().isEmpty()) {
            String keyword = queryDTO.getKeyword().trim();
            wrapper.and(w -> w.like(Orders::getDescription, keyword)
                           .or()
                           .like(Orders::getPickupCode, keyword));
        }
        
        if (queryDTO.getPickupLocation() != null && !queryDTO.getPickupLocation().trim().isEmpty()) {
            wrapper.like(Orders::getPickupLocation, queryDTO.getPickupLocation().trim());
        }
        
        if (queryDTO.getPickupCode() != null && !queryDTO.getPickupCode().trim().isEmpty()) {
            wrapper.like(Orders::getPickupCode, queryDTO.getPickupCode().trim());
        }
        
        // 动态排序
        String sortBy = queryDTO.getSortBy();
        String sortDirection = queryDTO.getSortDirection();
        
        if ("desc".equalsIgnoreCase(sortDirection)) {
            switch (sortBy) {
                case "createdAt" -> wrapper.orderByDesc(Orders::getCreatedAt);
                case "updatedAt" -> wrapper.orderByDesc(Orders::getUpdatedAt);
                case "reward" -> wrapper.orderByDesc(Orders::getReward);
                default -> wrapper.orderByDesc(Orders::getCreatedAt);
            }
        } else {
            switch (sortBy) {
                case "createdAt" -> wrapper.orderByAsc(Orders::getCreatedAt);
                case "updatedAt" -> wrapper.orderByAsc(Orders::getUpdatedAt);
                case "reward" -> wrapper.orderByAsc(Orders::getReward);
                default -> wrapper.orderByAsc(Orders::getCreatedAt);
            }
        }
        
        Page<Orders> orderPage = page(page, wrapper);
        
        // 转换为响应DTO
        Page<OrderResponseDTO> resultPage = new Page<>();
        BeanUtils.copyProperties(orderPage, resultPage, "records");
        
        resultPage.setRecords(
            orderPage.getRecords().stream()
                .map(this::buildOrderResponseDTO)
                .toList()
        );
        
        return resultPage;
    }

    @Override
    @Transactional
    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponseDTO updateOrderStatus(Integer orderId, OrderUpdateStatusDTO statusDTO) {
        Orders order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        OrderStatus newStatus = OrderStatus.fromCode(statusDTO.getStatus());

        // 验证状态转换是否合法
        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_TRANSITION_INVALID);
        }

        // 更新订单状态
        order.setStatus(newStatus.getCode());
        order.setUpdatedAt(LocalDateTime.now());
        
        // 如果状态为已完成，设置完成时间
        if (newStatus == OrderStatus.COMPLETED) {
            order.setCompletedAt(LocalDateTime.now());
        }

        if (!updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }

        return buildOrderResponseDTO(order);
    }

    @Override
    @Transactional
    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponseDTO cancelOrder(Integer orderId) {
        Orders order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        OrderStatus currentStatus = OrderStatus.fromCode(order.getStatus());
        
        // 只有待接单和已接单状态的订单可以取消
        if (currentStatus != OrderStatus.PENDING && currentStatus != OrderStatus.ACCEPTED) {
            throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
        }

        // 更新订单状态为已取消
        order.setStatus(OrderStatus.CANCELLED.getCode());
        order.setUpdatedAt(LocalDateTime.now());

        if (!updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }

        return buildOrderResponseDTO(order);
    }

    /**
     * 构建订单响应DTO
     */
    public OrderResponseDTO buildOrderResponseDTO(Orders order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        BeanUtils.copyProperties(order, dto);
        
        // 设置订单状态枚举
        dto.setStatus(OrderStatus.fromCode(order.getStatus()));
        
        // 设置客户信息
        Users customer = usersMapper.selectById(order.getCustomerId());
        if (customer != null) {
            OrderResponseDTO.UserSimpleDTO customerDTO = new OrderResponseDTO.UserSimpleDTO();
            BeanUtils.copyProperties(customer, customerDTO);
            dto.setCustomer(customerDTO);
        }
        
        // 设置快递类型信息
        ItemTypes itemType = itemTypesMapper.selectById(order.getTypeId());
        if (itemType != null) {
            OrderResponseDTO.ItemTypeDTO itemTypeDTO = new OrderResponseDTO.ItemTypeDTO();
            BeanUtils.copyProperties(itemType, itemTypeDTO);
            dto.setItemType(itemTypeDTO);
        }
        
        // 设置配送地址信息
        Addresses address = addressesMapper.selectById(order.getDeliveryAddressId());
        if (address != null) {
            AddressResponseDTO addressDTO = new AddressResponseDTO();
            BeanUtils.copyProperties(address, addressDTO);
            dto.setDeliveryAddress(addressDTO);
        }
        
        return dto;
    }

    @Override
    public Page<OrderResponseDTO> getOrdersByStatus(String status, Integer page, Integer size) {
        OrderQueryDTO queryDTO = new OrderQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setSize(size);
        queryDTO.setStatus(status);
        return getOrderList(queryDTO);
    }

    @Override
    public Page<OrderResponseDTO> getOrdersByCustomer(Integer customerId, Integer page, Integer size) {
        OrderQueryDTO queryDTO = new OrderQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setSize(size);
        queryDTO.setCustomerId(customerId);
        return getOrderList(queryDTO);
    }

    @Override
    public Page<OrderResponseDTO> getOrdersByCourier(Integer courierId, Integer page, Integer size) {
        OrderQueryDTO queryDTO = new OrderQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setSize(size);
        queryDTO.setCourierId(courierId);
        return getOrderList(queryDTO);
    }

    @Override
    public Page<OrderResponseDTO> getOrdersByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Integer page, Integer size) {
        OrderQueryDTO queryDTO = new OrderQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setSize(size);
        queryDTO.setStartTime(startTime);
        queryDTO.setEndTime(endTime);
        return getOrderList(queryDTO);
    }

    @Override
    public Page<OrderResponseDTO> searchOrders(String keyword, Integer page, Integer size) {
        OrderQueryDTO queryDTO = new OrderQueryDTO();
        queryDTO.setPage(page);
        queryDTO.setSize(size);
        queryDTO.setKeyword(keyword);
        return getOrderList(queryDTO);
    }

    @Override
    @Cacheable(value = "orderStatistics", key = "#customerId != null ? #customerId : 'all'")
    public OrderStatisticsDTO getOrderStatistics(Integer customerId) {
        OrderStatisticsDTO statistics = new OrderStatisticsDTO();
        
        // 基础查询条件
        LambdaQueryWrapper<Orders> baseWrapper = new LambdaQueryWrapper<>();
        if (customerId != null) {
            baseWrapper.eq(Orders::getCustomerId, customerId);
        }
        
        // 总订单数
        Long totalOrders = count(baseWrapper);
        statistics.setTotalOrders(totalOrders);
        
        if (totalOrders == 0) {
            // 如果没有订单，返回空统计
            statistics.setPendingOrders(0L);
            statistics.setAcceptedOrders(0L);
            statistics.setInDeliveryOrders(0L);
            statistics.setCompletedOrders(0L);
            statistics.setCancelledOrders(0L);
            statistics.setTotalAmount(BigDecimal.ZERO);
            statistics.setAverageAmount(BigDecimal.ZERO);
            statistics.setMonthlyOrders(0L);
            statistics.setMonthlyAmount(BigDecimal.ZERO);
            statistics.setCompletionRate(0.0);
            return statistics;
        }
        
        // 按状态统计
        statistics.setPendingOrders(countByStatus(customerId, OrderStatus.PENDING.getCode()));
        statistics.setAcceptedOrders(countByStatus(customerId, OrderStatus.ACCEPTED.getCode()));
        statistics.setInDeliveryOrders(countByStatus(customerId, OrderStatus.IN_DELIVERY.getCode()));
        statistics.setCompletedOrders(countByStatus(customerId, OrderStatus.COMPLETED.getCode()));
        statistics.setCancelledOrders(countByStatus(customerId, OrderStatus.CANCELLED.getCode()));
        
        // 计算完成率
        double completionRate = (statistics.getCompletedOrders().doubleValue() / totalOrders) * 100;
        statistics.setCompletionRate(Math.round(completionRate * 10.0) / 10.0);
        
        // 计算金额统计
        LambdaQueryWrapper<Orders> amountWrapper = new LambdaQueryWrapper<>();
        if (customerId != null) {
            amountWrapper.eq(Orders::getCustomerId, customerId);
        }
        List<Orders> allOrders = list(amountWrapper);
        
        BigDecimal totalAmount = allOrders.stream()
            .map(Orders::getReward)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.setTotalAmount(totalAmount);
        
        BigDecimal averageAmount = totalAmount.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP);
        statistics.setAverageAmount(averageAmount);
        
        // 本月统计
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime monthEnd = currentMonth.atEndOfMonth().atTime(23, 59, 59);
        
        LambdaQueryWrapper<Orders> monthlyWrapper = new LambdaQueryWrapper<>();
        if (customerId != null) {
            monthlyWrapper.eq(Orders::getCustomerId, customerId);
        }
        monthlyWrapper.ge(Orders::getCreatedAt, monthStart)
                    .le(Orders::getCreatedAt, monthEnd);
        
        Long monthlyOrders = count(monthlyWrapper);
        statistics.setMonthlyOrders(monthlyOrders);
        
        List<Orders> monthlyOrderList = list(monthlyWrapper);
        BigDecimal monthlyAmount = monthlyOrderList.stream()
            .map(Orders::getReward)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.setMonthlyAmount(monthlyAmount);
        
        return statistics;
    }
    
    /**
     * 按状态统计订单数量
     */
    private Long countByStatus(Integer customerId, String status) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        if (customerId != null) {
            wrapper.eq(Orders::getCustomerId, customerId);
        }
        wrapper.eq(Orders::getStatus, status);
        return count(wrapper);
    }

    @Override
    public Page<OrderResponseDTO> getAvailableOrders(AvailableOrderQueryDTO queryDTO) {
        Page<Orders> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        // 只查询待接单状态的订单
        wrapper.eq(Orders::getStatus, OrderStatus.PENDING.getCode());
        
        // 按快递类型筛选
        if (queryDTO.getTypeId() != null) {
            wrapper.eq(Orders::getTypeId, queryDTO.getTypeId());
        }
        
        // 按取件地点筛选
        if (queryDTO.getPickupLocation() != null && !queryDTO.getPickupLocation().trim().isEmpty()) {
            wrapper.like(Orders::getPickupLocation, queryDTO.getPickupLocation().trim());
        }
        
        // 按奖励金额范围筛选
        if (queryDTO.getMinReward() != null) {
            wrapper.ge(Orders::getReward, queryDTO.getMinReward());
        }
        if (queryDTO.getMaxReward() != null) {
            wrapper.le(Orders::getReward, queryDTO.getMaxReward());
        }
        
        // 排序
        if ("reward".equals(queryDTO.getSortBy())) {
            if ("asc".equals(queryDTO.getSortDirection())) {
                wrapper.orderByAsc(Orders::getReward);
            } else {
                wrapper.orderByDesc(Orders::getReward);
            }
        } else if ("updatedAt".equals(queryDTO.getSortBy())) {
            if ("asc".equals(queryDTO.getSortDirection())) {
                wrapper.orderByAsc(Orders::getUpdatedAt);
            } else {
                wrapper.orderByDesc(Orders::getUpdatedAt);
            }
        } else {
            // 默认按创建时间排序
            if ("asc".equals(queryDTO.getSortDirection())) {
                wrapper.orderByAsc(Orders::getCreatedAt);
            } else {
                wrapper.orderByDesc(Orders::getCreatedAt);
            }
        }
        
        Page<Orders> ordersPage = page(page, wrapper);
        
        // 转换为DTO
        Page<OrderResponseDTO> resultPage = new Page<>();
        BeanUtils.copyProperties(ordersPage, resultPage, "records");
        resultPage.setRecords(ordersPage.getRecords().stream()
                .map(this::buildOrderResponseDTO)
                .toList());
        
        return resultPage;
    }

    @Override
    @Transactional
    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponseDTO acceptOrderByCourier(Integer orderId, OrderAcceptDTO acceptDTO) {
        Orders order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 检查订单状态
        if (!OrderStatus.PENDING.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_ALREADY_ACCEPTED);
        }
        
        // 验证代取员是否存在
        Users courier = usersMapper.selectById(acceptDTO.getCourierId());
        if (courier == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 更新订单状态和代取员信息
        order.setCourierId(acceptDTO.getCourierId());
        order.setStatus(OrderStatus.ACCEPTED.getCode());
        order.setUpdatedAt(LocalDateTime.now());
        
        if (!updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }
        
        return buildOrderResponseDTO(order);
    }

    @Override
    public Page<OrderResponseDTO> getCourierOrders(Integer courierId, CourierOrderQueryDTO queryDTO) {
        Page<Orders> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getCourierId, courierId);
        
        // 按状态筛选
        if (queryDTO.getStatus() != null && !queryDTO.getStatus().trim().isEmpty()) {
            try {
                OrderStatus status = OrderStatus.valueOf(queryDTO.getStatus().trim().toUpperCase());
                wrapper.eq(Orders::getStatus, status.getCode());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(ErrorCode.INVALID_PARAMETER);
            }
        }
        
        // 按时间范围筛选
        if (queryDTO.getStartTime() != null && !queryDTO.getStartTime().trim().isEmpty()) {
            try {
                LocalDateTime startTime = LocalDateTime.parse(queryDTO.getStartTime().trim().replace(" ", "T"));
                wrapper.ge(Orders::getCreatedAt, startTime);
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.INVALID_PARAMETER);
            }
        }
        
        if (queryDTO.getEndTime() != null && !queryDTO.getEndTime().trim().isEmpty()) {
            try {
                LocalDateTime endTime = LocalDateTime.parse(queryDTO.getEndTime().trim().replace(" ", "T"));
                wrapper.le(Orders::getCreatedAt, endTime);
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.INVALID_PARAMETER);
            }
        }
        
        // 排序
        if ("reward".equals(queryDTO.getSortBy())) {
            if ("asc".equals(queryDTO.getSortDirection())) {
                wrapper.orderByAsc(Orders::getReward);
            } else {
                wrapper.orderByDesc(Orders::getReward);
            }
        } else if ("createdAt".equals(queryDTO.getSortBy())) {
            if ("asc".equals(queryDTO.getSortDirection())) {
                wrapper.orderByAsc(Orders::getCreatedAt);
            } else {
                wrapper.orderByDesc(Orders::getCreatedAt);
            }
        } else {
            // 默认按更新时间排序
            if ("asc".equals(queryDTO.getSortDirection())) {
                wrapper.orderByAsc(Orders::getUpdatedAt);
            } else {
                wrapper.orderByDesc(Orders::getUpdatedAt);
            }
        }
        
        Page<Orders> ordersPage = page(page, wrapper);
        
        // 转换为DTO
        Page<OrderResponseDTO> resultPage = new Page<>();
        BeanUtils.copyProperties(ordersPage, resultPage, "records");
        resultPage.setRecords(ordersPage.getRecords().stream()
                .map(this::buildOrderResponseDTO)
                .toList());
        
        return resultPage;
    }

    @Override
    @Transactional
    @CacheEvict(value = "orders", key = "#orderId")
    public OrderResponseDTO cancelAcceptance(Integer orderId, Integer courierId, String reason) {
        Orders order = getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 检查订单状态，只有已接单状态才能取消接单
        if (!OrderStatus.ACCEPTED.getCode().equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }
        
        // 检查是否是该代取员接的单
        if (!courierId.equals(order.getCourierId())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        
        // 恢复为待接单状态
        order.setCourierId(null);
        order.setStatus(OrderStatus.PENDING.getCode());
        order.setUpdatedAt(LocalDateTime.now());
        
        if (!updateById(order)) {
            throw new BusinessException(ErrorCode.ORDER_UPDATE_FAILED);
        }
        
        return buildOrderResponseDTO(order);
    }

    @Override
    public Page<AcceptanceHistoryDTO> getAcceptanceHistory(AcceptanceHistoryQueryDTO queryDTO) {
        Page<Orders> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已被接单的订单（有代取员ID的订单）
        wrapper.isNotNull(Orders::getCourierId);
        
        // 按代取员ID筛选
        if (queryDTO.getCourierId() != null) {
            wrapper.eq(Orders::getCourierId, queryDTO.getCourierId());
        }
        
        // 按客户ID筛选
        if (queryDTO.getCustomerId() != null) {
            wrapper.eq(Orders::getCustomerId, queryDTO.getCustomerId());
        }
        
        // 按订单状态筛选
        if (queryDTO.getStatus() != null && !queryDTO.getStatus().trim().isEmpty()) {
            wrapper.eq(Orders::getStatus, queryDTO.getStatus());
        }
        
        // 按取件地点筛选
        if (queryDTO.getPickupLocation() != null && !queryDTO.getPickupLocation().trim().isEmpty()) {
            wrapper.like(Orders::getPickupLocation, queryDTO.getPickupLocation());
        }
        
        // 按报酬范围筛选
        if (queryDTO.getMinReward() != null) {
            wrapper.ge(Orders::getReward, queryDTO.getMinReward());
        }
        if (queryDTO.getMaxReward() != null) {
            wrapper.le(Orders::getReward, queryDTO.getMaxReward());
        }
        
        // 按时间范围筛选
        if (queryDTO.getStartTime() != null && !queryDTO.getStartTime().trim().isEmpty()) {
            wrapper.ge(Orders::getCreatedAt, LocalDateTime.parse(queryDTO.getStartTime().replace(" ", "T")));
        }
        if (queryDTO.getEndTime() != null && !queryDTO.getEndTime().trim().isEmpty()) {
            wrapper.le(Orders::getCreatedAt, LocalDateTime.parse(queryDTO.getEndTime().replace(" ", "T")));
        }
        
        // 排序
        if (queryDTO.getSortBy() != null && !queryDTO.getSortBy().trim().isEmpty()) {
            boolean isAsc = "asc".equalsIgnoreCase(queryDTO.getSortDirection());
            switch (queryDTO.getSortBy()) {
                case "createdAt":
                    wrapper.orderBy(true, isAsc, Orders::getCreatedAt);
                    break;
                case "updatedAt":
                    wrapper.orderBy(true, isAsc, Orders::getUpdatedAt);
                    break;
                case "reward":
                    wrapper.orderBy(true, isAsc, Orders::getReward);
                    break;
                default:
                    wrapper.orderByDesc(Orders::getCreatedAt);
            }
        } else {
            wrapper.orderByDesc(Orders::getCreatedAt);
        }
        
        Page<Orders> orderPage = page(page, wrapper);
        
        // 转换为AcceptanceHistoryDTO
        Page<AcceptanceHistoryDTO> resultPage = new Page<>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        List<AcceptanceHistoryDTO> historyList = orderPage.getRecords().stream()
                .map(this::buildAcceptanceHistoryDTO)
                .toList();
        resultPage.setRecords(historyList);
        
        return resultPage;
    }

    @Override
    public Page<CourierWorkStatsDTO> getCourierWorkStats(CourierStatsQueryDTO queryDTO) {
        // 获取代取员列表
        LambdaQueryWrapper<Users> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(Users::getRole, "COURIER");
        
        if (queryDTO.getCourierId() != null) {
            userWrapper.eq(Users::getUserId, queryDTO.getCourierId());
        }
        
        List<Users> couriers = usersMapper.selectList(userWrapper);
        
        // 创建分页对象
        Page<CourierWorkStatsDTO> resultPage = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        // 计算分页
        int start = (queryDTO.getPage() - 1) * queryDTO.getSize();
        int end = Math.min(start + queryDTO.getSize(), couriers.size());
        
        if (start >= couriers.size()) {
            resultPage.setTotal(couriers.size());
            resultPage.setRecords(List.of());
            return resultPage;
        }
        
        List<Users> pagedCouriers = couriers.subList(start, end);
        
        // 为每个代取员生成统计数据
        List<CourierWorkStatsDTO> statsList = pagedCouriers.stream()
                .map(courier -> getCourierWorkStatsByCourier(
                        courier.getId(), 
                        queryDTO.getStatsType(), 
                        queryDTO.getStartTime(), 
                        queryDTO.getEndTime()
                ))
                .filter(stats -> {
                    // 应用筛选条件
                    if (queryDTO.getMinCompletedOrders() != null && stats.getCompletedOrders() < queryDTO.getMinCompletedOrders()) {
                        return false;
                    }
                    if (queryDTO.getMinEarnings() != null && stats.getTotalEarnings().compareTo(new BigDecimal(queryDTO.getMinEarnings())) < 0) {
                        return false;
                    }
                    if (queryDTO.getMinCompletionRate() != null && stats.getCompletionRate().compareTo(new BigDecimal(queryDTO.getMinCompletionRate())) < 0) {
                        return false;
                    }
                    if (queryDTO.getMinRating() != null && stats.getAverageRating().compareTo(new BigDecimal(queryDTO.getMinRating())) < 0) {
                        return false;
                    }
                    return true;
                })
                .toList();
        
        // 排序
        if (queryDTO.getSortBy() != null && !queryDTO.getSortBy().trim().isEmpty()) {
            boolean isAsc = "asc".equalsIgnoreCase(queryDTO.getSortDirection());
            statsList = statsList.stream()
                    .sorted((a, b) -> {
                        int result = 0;
                        switch (queryDTO.getSortBy()) {
                            case "totalEarnings":
                                result = a.getTotalEarnings().compareTo(b.getTotalEarnings());
                                break;
                            case "completedOrders":
                                result = Integer.compare(a.getCompletedOrders(), b.getCompletedOrders());
                                break;
                            case "completionRate":
                                result = a.getCompletionRate().compareTo(b.getCompletionRate());
                                break;
                            case "averageRating":
                                result = a.getAverageRating().compareTo(b.getAverageRating());
                                break;
                            default:
                                result = a.getTotalEarnings().compareTo(b.getTotalEarnings());
                        }
                        return isAsc ? result : -result;
                    })
                    .toList();
        }
        
        resultPage.setTotal(statsList.size());
        resultPage.setRecords(statsList);
        
        return resultPage;
    }

    @Override
    public CourierWorkStatsDTO getCourierWorkStatsByCourier(Integer courierId, String statsType, String startTime, String endTime) {
        // 获取代取员信息
        Users courier = usersMapper.selectById(courierId);
        if (courier == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 确定时间范围
        LocalDateTime start, end;
        if (startTime != null && endTime != null) {
            try {
                start = LocalDateTime.parse(startTime.replace(" ", "T"));
                end = LocalDateTime.parse(endTime.replace(" ", "T"));
                
                // 验证日期范围的合理性
                if (start.isAfter(end)) {
                    throw new BusinessException(ErrorCode.INVALID_PARAMETER, "开始时间不能晚于结束时间");
                }
            } catch (Exception e) {
                throw new BusinessException(ErrorCode.INVALID_PARAMETER, "日期格式错误，请使用格式：yyyy-MM-dd HH:mm:ss");
            }
        } else {
            // 根据统计类型设置默认时间范围
            LocalDateTime now = LocalDateTime.now();
            switch (statsType != null ? statsType.toUpperCase() : "MONTHLY") {
                case "DAILY":
                    start = now.toLocalDate().atStartOfDay();
                    end = now;
                    break;
                case "WEEKLY":
                    start = now.minusWeeks(1);
                    end = now;
                    break;
                case "YEARLY":
                    start = now.minusYears(1);
                    end = now;
                    break;
                default: // MONTHLY
                    start = now.minusMonths(1);
                    end = now;
            }
        }
        
        // 查询代取员的订单
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getCourierId, courierId)
                .ge(Orders::getCreatedAt, start)
                .le(Orders::getCreatedAt, end);
        
        List<Orders> orders = list(wrapper);
        
        // 计算统计数据
        CourierWorkStatsDTO stats = new CourierWorkStatsDTO();
        stats.setCourierId(courierId);
        stats.setCourierName(courier.getUsername());
        stats.setStatsType(statsType != null ? statsType : "MONTHLY");
        // 直接使用LocalDateTime对象，不进行字符串转换
        stats.setStartTime(start);
        stats.setEndTime(end);
        
        // 计算各种订单数量
        int totalAcceptedOrders = 0;
        int completedOrders = 0;
        int cancelledOrders = 0;
        int inProgressOrders = 0;
        BigDecimal totalEarnings = BigDecimal.ZERO;
        
        for (Orders order : orders) {
            totalAcceptedOrders++;
            
            String status = order.getStatus();
            if (OrderStatus.COMPLETED.getCode().equals(status)) {
                completedOrders++;
                totalEarnings = totalEarnings.add(order.getReward());
            } else if (OrderStatus.CANCELLED.getCode().equals(status)) {
                cancelledOrders++;
            } else {
                inProgressOrders++;
            }
        }
        
        stats.setTotalAcceptedOrders(totalAcceptedOrders);
        stats.setCompletedOrders(completedOrders);
        stats.setCancelledOrders(cancelledOrders);
        stats.setInProgressOrders(inProgressOrders);
        
        // 计算完成率和取消率
        if (totalAcceptedOrders > 0) {
            stats.setCompletionRate(BigDecimal.valueOf(completedOrders)
                    .divide(BigDecimal.valueOf(totalAcceptedOrders), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
            stats.setCancellationRate(BigDecimal.valueOf(cancelledOrders)
                    .divide(BigDecimal.valueOf(totalAcceptedOrders), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)));
        } else {
            stats.setCompletionRate(BigDecimal.ZERO);
            stats.setCancellationRate(BigDecimal.ZERO);
        }
        
        // 收入统计
        stats.setTotalEarnings(totalEarnings);
        stats.setAverageEarningsPerOrder(completedOrders > 0 ? 
                totalEarnings.divide(BigDecimal.valueOf(completedOrders), 2, RoundingMode.HALF_UP) : 
                BigDecimal.ZERO);
        
        // 设置默认值（实际项目中可能需要从评价表查询）
        stats.setAverageRating(BigDecimal.valueOf(4.5)); // 默认评分
        
        return stats;
    }

    /**
     * 构建接单历史记录DTO
     */
    private AcceptanceHistoryDTO buildAcceptanceHistoryDTO(Orders order) {
        AcceptanceHistoryDTO dto = new AcceptanceHistoryDTO();
        
        dto.setOrderId(order.getId());
        dto.setCourierId(order.getCourierId());
        dto.setPickupLocation(order.getPickupLocation());
        dto.setReward(order.getReward());
        dto.setStatus(order.getStatus());
        
        // 使用LocalDateTime字段，避免字符串转换问题
        dto.setAcceptedAt(order.getCreatedAt());
        dto.setCompletedAt(OrderStatus.COMPLETED.getCode().equals(order.getStatus()) ? order.getUpdatedAt() : null);
        dto.setCancelledAt(OrderStatus.CANCELLED.getCode().equals(order.getStatus()) ? order.getUpdatedAt() : null);
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        
        // 获取代取员姓名
        if (order.getCourierId() != null) {
            Users courier = usersMapper.selectById(order.getCourierId());
            if (courier != null) {
                dto.setCourierName(courier.getUsername());
            }
        }
        
        return dto;
    }
}




