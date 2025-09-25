package com.itzhou.express_delivery.config;

import com.itzhou.express_delivery.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security配置类
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 安全过滤器链配置
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF（使用JWT不需要CSRF保护）
            .csrf(AbstractHttpConfigurer::disable)
            
            // 禁用CORS（后续会单独配置）
            .cors(AbstractHttpConfigurer::disable)
            
            // 设置会话管理为无状态
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            
            // 配置请求授权
            .authorizeHttpRequests(auth -> auth
                // 公开访问的端点
                .requestMatchers(
                    "/auth/**",               // 认证相关接口（相对于context-path）
                    "/v1/users/register",     // 用户注册接口（相对于context-path）
                    "/v1/users/login",        // 用户登录接口（相对于context-path）
                    "/v1/test/**",            // 测试接口（相对于context-path）
                    "/item-types",            // 物品类型查询（公开）
                    "/swagger-ui/**",         // Swagger UI（相对于context-path）
                    "/swagger-ui/index.html", // Swagger UI 主页（相对于context-path）
                    "/v3/api-docs/**",        // OpenAPI文档（相对于context-path）
                    "/swagger-resources/**",  // Swagger资源
                    "/webjars/**",           // Web资源
                    "/favicon.ico",          // 网站图标
                    "/error",                // 错误页面
                    "/actuator/**"           // 监控端点
                ).permitAll()
                
                // 需要认证的端点（相对于context-path）
                .requestMatchers("/v1/**").authenticated()
                
                // 其他所有请求都需要认证
                .anyRequest().authenticated()
            )
            
            // 禁用默认的登录页面
            .formLogin(AbstractHttpConfigurer::disable)
            
            // 禁用HTTP Basic认证
            .httpBasic(AbstractHttpConfigurer::disable)
            
            // 添加JWT认证过滤器
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}