package com.itzhou.express_delivery.service;

import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.entity.Users;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

/**
* @author 32584
* @description 针对表【users】的数据库操作Service
* @createDate 2025-09-24 10:43:26
*/
public interface UsersService extends IService<Users> {

    /**
     * 用户注册
     * @param registerDTO 注册信息
     * @return 注册结果
     */
    Result<Users> register(UserRegisterDTO registerDTO);

    /**
     * 用户登录
     * @param loginDTO 登录信息
     * @return 登录结果，包含token和用户信息
     */
    Result<LoginResponseDTO> login(UserLoginDTO loginDTO);

    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户信息
     */
    Users findByUsername(String username);

    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    Result<UserInfoResponseDTO> getUserInfo(Integer userId);

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param updateDTO 更新信息
     * @return 更新结果
     */
    Result<UserInfoResponseDTO> updateUserInfo(Integer userId, UserUpdateDTO updateDTO);

    /**
     * 修改密码
     * @param userId 用户ID
     * @param passwordChangeDTO 密码修改信息
     * @return 修改结果
     */
    Result<Void> changePassword(Integer userId, PasswordChangeDTO passwordChangeDTO);

    /**
     * 上传头像
     * @param userId 用户ID
     * @param file 头像文件
     * @return 上传结果
     */
    Result<String> uploadAvatar(Integer userId, MultipartFile file);

    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param statusUpdateDTO 状态更新信息
     * @return 更新结果
     */
    Result<Void> updateUserStatus(Integer userId, UserStatusUpdateDTO statusUpdateDTO);
}
