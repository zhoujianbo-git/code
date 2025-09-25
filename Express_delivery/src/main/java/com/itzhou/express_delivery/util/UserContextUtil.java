package com.itzhou.express_delivery.util;

import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 用户上下文工具类
 * 用于获取当前登录用户信息
 */
@Slf4j
@Component
public class UserContextUtil {

    /**
     * 获取当前登录用户ID
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        try {
            // 方法1：从Spring Security上下文获取
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof Long) {
                return (Long) authentication.getPrincipal();
            }

            // 方法2：从HttpServletRequest属性获取
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                Object userId = request.getAttribute("userId");
                if (userId != null) {
                    if (userId instanceof Long) {
                        return (Long) userId;
                    } else if (userId instanceof Integer) {
                        return ((Integer) userId).longValue();
                    } else if (userId instanceof String) {
                        return Long.parseLong((String) userId);
                    }
                }
            }

            log.warn("无法获取当前登录用户ID");
            throw new BusinessException(ErrorCode.USER_NOT_LOGIN);
        } catch (Exception e) {
            log.error("获取当前用户ID时发生异常", e);
            throw new BusinessException(ErrorCode.USER_NOT_LOGIN);
        }
    }

    /**
     * 获取当前登录用户名
     * @return 用户名
     */
    public static String getCurrentUsername() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                Object username = request.getAttribute("username");
                if (username instanceof String) {
                    return (String) username;
                }
            }

            log.warn("无法获取当前登录用户名");
            return null;
        } catch (Exception e) {
            log.error("获取当前用户名时发生异常", e);
            return null;
        }
    }

    /**
     * 获取当前登录用户类型
     * @return 用户类型
     */
    public static String getCurrentUserType() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                Object userType = request.getAttribute("userType");
                if (userType instanceof String) {
                    return (String) userType;
                }
            }

            log.warn("无法获取当前登录用户类型");
            return null;
        } catch (Exception e) {
            log.error("获取当前用户类型时发生异常", e);
            return null;
        }
    }

    /**
     * 获取当前登录用户ID（Integer类型）
     * 为了兼容现有代码中使用Integer类型的customerId
     * @return 用户ID
     */
    public static Integer getCurrentUserIdAsInteger() {
        Long userId = getCurrentUserId();
        return userId != null ? userId.intValue() : null;
    }

    /**
     * 检查当前用户是否已登录
     * @return true表示已登录，false表示未登录
     */
    public static boolean isUserLoggedIn() {
        try {
            getCurrentUserId();
            return true;
        } catch (BusinessException e) {
            return false;
        }
    }

    /**
     * 检查当前用户是否为指定类型
     * @param userType 用户类型
     * @return true表示是指定类型，false表示不是
     */
    public static boolean isUserType(String userType) {
        String currentUserType = getCurrentUserType();
        return userType != null && userType.equalsIgnoreCase(currentUserType);
    }

    /**
     * 检查当前用户是否为客户
     * @return true表示是客户，false表示不是
     */
    public static boolean isCustomer() {
        return isUserType("customer");
    }

    /**
     * 检查当前用户是否为代取员
     * @return true表示是代取员，false表示不是
     */
    public static boolean isCourier() {
        return isUserType("courier");
    }

    /**
     * 检查当前用户是否为管理员
     * @return true表示是管理员，false表示不是
     */
    public static boolean isAdmin() {
        return isUserType("admin");
    }
}