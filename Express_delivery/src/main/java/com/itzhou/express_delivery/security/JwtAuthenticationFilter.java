package com.itzhou.express_delivery.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * JWT认证过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    /**
     * 不需要认证的路径（考虑context-path: /api）
     */
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/api/auth/login",
            "/api/auth/register", 
            "/api/auth/refresh",
            "/api/v1/users/register",
            "/api/v1/users/login",
            "/api/v1/test",
            "/api/swagger-ui",
            "/api/v3/api-docs",
            "/api/swagger-resources",
            "/api/webjars",
            "/api/favicon.ico",
            "/api/error",
            "/api/actuator"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        
        // 检查是否为排除路径
        if (isExcludedPath(requestPath)) {
            log.debug("路径 {} 在排除列表中，跳过JWT认证", requestPath);
            filterChain.doFilter(request, response);
            return;
        }
        
        log.debug("路径 {} 需要JWT认证", requestPath);

        try {
            // 从请求头中获取Token
            String token = getTokenFromRequest(request);
            
            if (!StringUtils.hasText(token)) {
                log.warn("Token缺失，路径: {}", requestPath);
                handleAuthenticationError(response, ErrorCode.TOKEN_MISSING, "Token缺失");
                return;
            }

            log.debug("开始验证JWT Token，路径: {}, Token前缀: {}...", requestPath, 
                    token.length() > 10 ? token.substring(0, 10) : token);

            // 验证Token
            if (!jwtUtil.validateAccessToken(token)) {
                log.warn("Token验证失败，路径: {}", requestPath);
                handleAuthenticationError(response, ErrorCode.TOKEN_INVALID, "Token无效或已过期");
                return;
            }

            log.debug("Token验证成功，开始提取用户信息");

            // 从Token中获取用户信息
            Long userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);
            String userType = jwtUtil.getUserTypeFromToken(token);

            log.debug("成功提取用户信息: userId={}, username={}, userType={}", userId, username, userType);

            if (userId == null || !StringUtils.hasText(username)) {
                handleAuthenticationError(response, ErrorCode.TOKEN_INVALID, "Token信息不完整");
                return;
            }

            // 创建认证对象
            List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + (userType != null ? userType : "USER"))
            );

            UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(userId, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // 设置用户信息到请求属性中，方便后续使用
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            request.setAttribute("userType", userType);

            // 设置认证信息到安全上下文
            SecurityContextHolder.getContext().setAuthentication(authentication);

            log.debug("用户认证成功: userId={}, username={}, userType={}", userId, username, userType);

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.warn("JWT Token已过期: {}", e.getMessage());
            handleAuthenticationError(response, ErrorCode.TOKEN_EXPIRED, "Token已过期，请重新登录");
            return;
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            log.warn("JWT Token格式错误: {}", e.getMessage());
            handleAuthenticationError(response, ErrorCode.TOKEN_INVALID, "Token格式错误");
            return;
        } catch (io.jsonwebtoken.SignatureException e) {
            log.warn("JWT Token签名验证失败: {}", e.getMessage());
            handleAuthenticationError(response, ErrorCode.TOKEN_INVALID, "Token签名验证失败");
            return;
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            log.warn("不支持的JWT Token: {}", e.getMessage());
            handleAuthenticationError(response, ErrorCode.TOKEN_INVALID, "不支持的Token格式");
            return;
        } catch (IllegalArgumentException e) {
            log.warn("JWT Token参数错误: {}", e.getMessage());
            handleAuthenticationError(response, ErrorCode.TOKEN_INVALID, "Token参数错误");
            return;
        } catch (Exception e) {
            log.error("JWT认证过程中发生未知异常: {}", e.getMessage(), e);
            handleAuthenticationError(response, ErrorCode.SYSTEM_ERROR, "系统内部错误，请稍后重试");
            return;
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 从请求中获取Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // 从Authorization头获取
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        // 从请求参数获取（用于某些特殊场景）
        String tokenParam = request.getParameter("token");
        if (StringUtils.hasText(tokenParam)) {
            return tokenParam;
        }

        return null;
    }

    /**
     * 检查是否为排除路径
     */
    private boolean isExcludedPath(String requestPath) {
        // 直接匹配完整路径
        if (EXCLUDED_PATHS.contains(requestPath)) {
            return true;
        }
        
        // 使用startsWith匹配，支持路径前缀匹配
        return EXCLUDED_PATHS.stream().anyMatch(excludedPath -> {
            // 对于以通配符结尾的路径，使用startsWith匹配
            if (excludedPath.endsWith("/") || requestPath.startsWith(excludedPath + "/")) {
                return requestPath.startsWith(excludedPath);
            }
            // 精确匹配或前缀匹配
            return requestPath.equals(excludedPath) || requestPath.startsWith(excludedPath + "/");
        });
    }

    /**
     * 处理认证错误
     */
    private void handleAuthenticationError(HttpServletResponse response, ErrorCode errorCode, String message) 
            throws IOException {
        
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        Result<Void> result = Result.error(errorCode.getCode(), message);
        String jsonResponse = objectMapper.writeValueAsString(result);
        
        response.getWriter().write(jsonResponse);
        response.getWriter().flush();
        
        log.warn("认证失败: {} - {}", errorCode.getCode(), message);
    }

    /**
     * 清除安全上下文
     */
    @Override
    public void destroy() {
        SecurityContextHolder.clearContext();
        super.destroy();
    }
}