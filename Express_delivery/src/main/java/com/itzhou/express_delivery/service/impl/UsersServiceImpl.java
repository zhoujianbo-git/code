package com.itzhou.express_delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.dto.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import com.itzhou.express_delivery.entity.Users;
import com.itzhou.express_delivery.exception.BusinessException;
import com.itzhou.express_delivery.service.UsersService;
import com.itzhou.express_delivery.mapper.UsersMapper;
import com.itzhou.express_delivery.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

/**
* @author 32584
* @description 针对表【users】的数据库操作Service实现
* @createDate 2025-09-24 10:43:26
*/
@Slf4j
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users>
    implements UsersService{

    @Autowired
    private UsersMapper usersMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Result<Users> register(UserRegisterDTO registerDTO) {
        log.info("开始用户注册: {}", registerDTO.getUsername());
        
        try {
            // 检查用户名是否已存在
            if (existsByUsername(registerDTO.getUsername())) {
                log.warn("用户注册失败，用户名已存在: {}", registerDTO.getUsername());
                return Result.badRequest("用户名已存在");
            }
            
            // 创建用户实体
            Users user = new Users();
            BeanUtils.copyProperties(registerDTO, user);
            
            // 加密密码
            String encodedPassword = passwordEncoder.encode(registerDTO.getPassword());
            user.setPassword(encodedPassword);
            
            // 设置默认值
            user.setBalance(BigDecimal.ZERO);
            user.setStatus("ACTIVE");
            user.setCreatedAt(new Date());
            user.setUpdatedAt(new Date());
            
            // 保存用户
            boolean saved = save(user);
            if (!saved) {
                log.error("用户注册失败，数据库保存失败: {}", registerDTO.getUsername());
                throw new BusinessException(ErrorCode.SYSTEM_ERROR);
            }
            
            // 清除密码字段，避免返回给前端
            user.setPassword(null);
            
            log.info("用户注册成功: userId={}, username={}", user.getUserId(), user.getUsername());
            return Result.created(user);
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("用户注册异常: username={}", registerDTO.getUsername(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public Result<LoginResponseDTO> login(UserLoginDTO loginDTO) {
        log.info("用户登录尝试: {}", loginDTO.getUsername());
        
        try {
            // 查找用户
            Users user = findByUsername(loginDTO.getUsername());
            if (user == null) {
                log.warn("用户登录失败，用户不存在: {}", loginDTO.getUsername());
                return Result.badRequest("用户名或密码错误");
            }
            
            // 检查用户状态
            if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                log.warn("用户登录失败，用户状态异常: username={}, status={}", loginDTO.getUsername(), user.getStatus());
                return Result.badRequest("用户状态异常，无法登录");
            }
            
            // 验证密码
            if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
                log.warn("用户登录失败，密码错误: {}", loginDTO.getUsername());
                return Result.badRequest("用户名或密码错误");
            }
            
            // 生成JWT token
            String token = jwtUtil.generateAccessToken(
                Long.valueOf(user.getUserId()), 
                user.getUsername(), 
                user.getRole()
            );
            
            // 构建用户信息
            LoginResponseDTO.UserInfoDTO userInfo = new LoginResponseDTO.UserInfoDTO(
                user.getUserId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole(),
                user.getPhone(),
                user.getStudentId()
            );
            
            // 构建登录响应
            LoginResponseDTO response = new LoginResponseDTO(token, userInfo);
            
            log.info("用户登录成功: userId={}, username={}", user.getUserId(), user.getUsername());
            return Result.success(response);
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("用户登录异常: username={}", loginDTO.getUsername(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        // 使用QueryWrapper构建查询条件
        QueryWrapper<Users> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);

        // 调用exists方法判断是否存在
        boolean exists = usersMapper.exists(queryWrapper);

        // 返回实际查询结果
        return exists;
    }

    @Override
    public Users findByUsername(String username) {
        QueryWrapper<Users> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return usersMapper.selectOne(queryWrapper);
    }

    @Override
    public Result<UserInfoResponseDTO> getUserInfo(Integer userId) {
        log.info("获取用户信息: userId={}", userId);
        
        try {
            Users user = getById(userId);
            if (user == null) {
                log.warn("用户不存在: userId={}", userId);
                return Result.notFound("用户不存在");
            }
            
            UserInfoResponseDTO userInfo = new UserInfoResponseDTO();
            BeanUtils.copyProperties(user, userInfo);
            
            log.info("获取用户信息成功: userId={}", userId);
            return Result.success(userInfo);
            
        } catch (Exception e) {
            log.error("获取用户信息异常: userId={}", userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public Result<UserInfoResponseDTO> updateUserInfo(Integer userId, UserUpdateDTO updateDTO) {
        log.info("更新用户信息: userId={}", userId);
        
        try {
            Users user = getById(userId);
            if (user == null) {
                log.warn("用户不存在: userId={}", userId);
                return Result.notFound("用户不存在");
            }
            
            // 更新用户信息
            if (updateDTO.getRealName() != null) {
                user.setRealName(updateDTO.getRealName());
            }
            if (updateDTO.getPhone() != null) {
                user.setPhone(updateDTO.getPhone());
            }
            if (updateDTO.getStudentId() != null) {
                user.setStudentId(updateDTO.getStudentId());
            }
            if (updateDTO.getAvatarUrl() != null) {
                user.setAvatarUrl(updateDTO.getAvatarUrl());
            }
            
            user.setUpdatedAt(new Date());
            
            boolean updated = updateById(user);
            if (!updated) {
                log.error("更新用户信息失败: userId={}", userId);
                throw new BusinessException(ErrorCode.SYSTEM_ERROR);
            }
            
            UserInfoResponseDTO userInfo = new UserInfoResponseDTO();
            BeanUtils.copyProperties(user, userInfo);
            
            log.info("更新用户信息成功: userId={}", userId);
            return Result.success(userInfo);
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新用户信息异常: userId={}", userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public Result<Void> changePassword(Integer userId, PasswordChangeDTO passwordChangeDTO) {
        log.info("修改密码: userId={}", userId);
        
        try {
            Users user = getById(userId);
            if (user == null) {
                log.warn("用户不存在: userId={}", userId);
                return Result.notFound("用户不存在");
            }
            
            // 验证原密码
            if (!passwordEncoder.matches(passwordChangeDTO.getOldPassword(), user.getPassword())) {
                log.warn("修改密码失败，原密码错误: userId={}", userId);
                return Result.badRequest("原密码错误");
            }
            
            // 加密新密码
            String encodedNewPassword = passwordEncoder.encode(passwordChangeDTO.getNewPassword());
            user.setPassword(encodedNewPassword);
            user.setUpdatedAt(new Date());
            
            boolean updated = updateById(user);
            if (!updated) {
                log.error("修改密码失败: userId={}", userId);
                throw new BusinessException(ErrorCode.SYSTEM_ERROR);
            }
            
            log.info("修改密码成功: userId={}", userId);
            return Result.success(null);
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("修改密码异常: userId={}", userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public Result<String> uploadAvatar(Integer userId, MultipartFile file) {
        log.info("上传头像: userId={}", userId);
        
        try {
            Users user = getById(userId);
            if (user == null) {
                log.warn("用户不存在: userId={}", userId);
                return Result.notFound("用户不存在");
            }
            
            // 检查文件
            if (file.isEmpty()) {
                return Result.badRequest("文件不能为空");
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.badRequest("只能上传图片文件");
            }
            
            // 检查文件大小（限制为2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.badRequest("文件大小不能超过2MB");
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : ".jpg";
            String filename = "avatar_" + userId + "_" + UUID.randomUUID().toString() + extension;
            
            // 创建上传目录
            String uploadDir = "uploads/avatars/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // 保存文件
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath);
            
            // 生成访问URL
            String avatarUrl = "/api/v1/files/avatars/" + filename;
            
            // 更新用户头像URL
            user.setAvatarUrl(avatarUrl);
            user.setUpdatedAt(new Date());
            updateById(user);
            
            log.info("上传头像成功: userId={}, avatarUrl={}", userId, avatarUrl);
            return Result.success(avatarUrl);
            
        } catch (IOException e) {
            log.error("上传头像失败，文件操作异常: userId={}", userId, e);
            return Result.error("文件上传失败");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("上传头像异常: userId={}", userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public Result<Void> updateUserStatus(Integer userId, UserStatusUpdateDTO statusUpdateDTO) {
        log.info("更新用户状态: userId={}, status={}", userId, statusUpdateDTO.getStatus());
        
        try {
            Users user = getById(userId);
            if (user == null) {
                log.warn("用户不存在: userId={}", userId);
                return Result.notFound("用户不存在");
            }
            
            user.setStatus(statusUpdateDTO.getStatus());
            user.setUpdatedAt(new Date());
            
            boolean updated = updateById(user);
            if (!updated) {
                log.error("更新用户状态失败: userId={}", userId);
                throw new BusinessException(ErrorCode.SYSTEM_ERROR);
            }
            
            log.info("更新用户状态成功: userId={}, status={}", userId, statusUpdateDTO.getStatus());
            return Result.success(null);
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新用户状态异常: userId={}", userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }
}




