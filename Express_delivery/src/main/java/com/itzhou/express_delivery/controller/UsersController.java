package com.itzhou.express_delivery.controller;

import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.dto.*;
import org.springframework.web.multipart.MultipartFile;
import com.itzhou.express_delivery.entity.Users;
import com.itzhou.express_delivery.service.UsersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;

/**
 * 用户管理控制器
 */
@Slf4j
@Tag(name = "用户管理", description = "用户注册、登录等相关接口")
@RestController
@RequestMapping("/v1/users")
public class UsersController {
    
    @Autowired
    private UsersService usersService;
    
    /**
     * 用户注册
     */
    @Operation(summary = "用户注册", description = "创建新用户账户")
    @PostMapping("/register")
    public Result<Users> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        log.info("用户注册请求: {}", registerDTO.getUsername());
        return usersService.register(registerDTO);
    }
    
    /**
     * 用户登录
     */
    @Operation(summary = "用户登录", description = "用户登录验证，返回JWT token")
    @PostMapping("/login")
    public Result<LoginResponseDTO> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        log.info("用户登录请求: {}", loginDTO.getUsername());
        return usersService.login(loginDTO);
    }

    /**
     * 获取用户信息
     */
    @Operation(summary = "获取用户信息", description = "根据用户ID获取用户详细信息")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{userId}")
    public Result<UserInfoResponseDTO> getUserInfo(@PathVariable Integer userId) {
        log.info("获取用户信息请求: userId={}", userId);
        return usersService.getUserInfo(userId);
    }

    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息", description = "更新用户的基本信息")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{userId}")
    public Result<UserInfoResponseDTO> updateUserInfo(
            @PathVariable Integer userId,
            @Valid @RequestBody UserUpdateDTO updateDTO) {
        log.info("更新用户信息请求: userId={}", userId);
        return usersService.updateUserInfo(userId, updateDTO);
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码", description = "修改用户登录密码")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{userId}/password")
    public Result<Void> changePassword(
            @PathVariable Integer userId,
            @Valid @RequestBody PasswordChangeDTO passwordChangeDTO) {
        log.info("修改密码请求: userId={}", userId);
        return usersService.changePassword(userId, passwordChangeDTO);
    }

    /**
     * 上传头像
     */
    @Operation(summary = "上传头像", description = "上传用户头像图片")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/{userId}/avatar")
    public Result<String> uploadAvatar(
            @PathVariable Integer userId,
            @RequestParam("file") MultipartFile file) {
        log.info("上传头像请求: userId={}", userId);
        return usersService.uploadAvatar(userId, file);
    }

    /**
     * 更新用户状态
     */
    @Operation(summary = "更新用户状态", description = "管理员更新用户账户状态")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{userId}/status")
    public Result<Void> updateUserStatus(
            @PathVariable Integer userId,
            @Valid @RequestBody UserStatusUpdateDTO statusUpdateDTO) {
        log.info("更新用户状态请求: userId={}, status={}", userId, statusUpdateDTO.getStatus());
        return usersService.updateUserStatus(userId, statusUpdateDTO);
    }
}
