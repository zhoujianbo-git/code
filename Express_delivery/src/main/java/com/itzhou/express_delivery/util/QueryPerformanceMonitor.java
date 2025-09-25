package com.itzhou.express_delivery.util;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 查询性能监控工具类
 * 用于监控订单查询方法的执行时间
 */
@Aspect
@Component
@Slf4j
public class QueryPerformanceMonitor {

    /**
     * 监控OrdersService中的查询方法
     */
    @Around("execution(* com.itzhou.express_delivery.service.impl.OrdersServiceImpl.get*(..))")
    public Object monitorQueryPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        try {
            Object result = joinPoint.proceed();
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            // 记录执行时间
            if (executionTime > 1000) { // 超过1秒的查询记录为警告
                log.warn("慢查询检测 - 方法: {}, 参数: {}, 执行时间: {}ms", 
                        methodName, args, executionTime);
            } else if (executionTime > 500) { // 超过500ms的查询记录为信息
                log.info("查询性能监控 - 方法: {}, 执行时间: {}ms", 
                        methodName, executionTime);
            } else {
                log.debug("查询性能监控 - 方法: {}, 执行时间: {}ms", 
                        methodName, executionTime);
            }
            
            return result;
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            log.error("查询异常 - 方法: {}, 参数: {}, 执行时间: {}ms, 异常: {}", 
                    methodName, args, executionTime, e.getMessage());
            throw e;
        }
    }

    /**
     * 监控分页查询方法
     */
    @Around("execution(* com.itzhou.express_delivery.service.impl.OrdersServiceImpl.*Page*(..))")
    public Object monitorPageQueryPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        try {
            Object result = joinPoint.proceed();
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            // 分页查询性能监控
            if (executionTime > 2000) { // 分页查询超过2秒记录为警告
                log.warn("分页查询慢查询 - 方法: {}, 参数: {}, 执行时间: {}ms", 
                        methodName, args, executionTime);
            } else if (executionTime > 1000) {
                log.info("分页查询性能监控 - 方法: {}, 执行时间: {}ms", 
                        methodName, executionTime);
            }
            
            return result;
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            log.error("分页查询异常 - 方法: {}, 参数: {}, 执行时间: {}ms, 异常: {}", 
                    methodName, args, executionTime, e.getMessage());
            throw e;
        }
    }
}