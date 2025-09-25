package com.itzhou.express_delivery.service;

import com.itzhou.express_delivery.entity.Addresses;
import com.itzhou.express_delivery.dto.*;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
* @author 32584
* @description 针对表【addresses】的数据库操作Service
* @createDate 2025-09-24 10:43:26
*/
public interface AddressesService extends IService<Addresses> {
    
    /**
     * 添加收货地址
     * @param userId 用户ID
     * @param addressCreateDTO 地址信息
     * @return 地址响应DTO
     */
    AddressResponseDTO addAddress(Integer userId, AddressCreateDTO addressCreateDTO);
    
    /**
     * 获取用户地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<AddressResponseDTO> getUserAddresses(Integer userId);
    
    /**
     * 更新地址信息
     * @param userId 用户ID
     * @param addressId 地址ID
     * @param addressUpdateDTO 更新信息
     * @return 更新后的地址信息
     */
    AddressResponseDTO updateAddress(Integer userId, Integer addressId, AddressUpdateDTO addressUpdateDTO);
    
    /**
     * 删除地址
     * @param userId 用户ID
     * @param addressId 地址ID
     */
    void deleteAddress(Integer userId, Integer addressId);
    
    /**
     * 设置默认地址
     * @param addressId 地址ID
     * @param userId 用户ID
     */
    void setDefaultAddress(Integer addressId, Integer userId);

    /**
     * 获取支持的校区列表
     * @return 校区列表
     */
    List<String> getSupportedCampuses();
}
