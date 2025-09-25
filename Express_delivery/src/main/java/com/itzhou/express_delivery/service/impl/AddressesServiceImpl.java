package com.itzhou.express_delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itzhou.express_delivery.common.ErrorCode;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.entity.Addresses;
import com.itzhou.express_delivery.exception.BusinessException;
import com.itzhou.express_delivery.mapper.AddressesMapper;
import com.itzhou.express_delivery.service.AddressesService;
import com.itzhou.express_delivery.validation.BuildingValidator;
import com.itzhou.express_delivery.validation.CampusValidator;
import com.itzhou.express_delivery.validation.RoomValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author 32584
* @description 针对表【addresses】的数据库操作Service实现
* @createDate 2025-09-24 10:43:26
*/
@Slf4j
@Service
public class AddressesServiceImpl extends ServiceImpl<AddressesMapper, Addresses>
    implements AddressesService{

    @Override
    public AddressResponseDTO addAddress(Integer userId, AddressCreateDTO addressCreateDTO) {
        try {
            // 验证地址信息
            CampusValidator.validateCampus(addressCreateDTO.getCampus());
            BuildingValidator.validateBuilding(addressCreateDTO.getBuilding());
            RoomValidator.validateRoom(addressCreateDTO.getRoom());

            // 如果设置为默认地址，先将其他地址设为非默认
            if (addressCreateDTO.getIsDefault() != null && addressCreateDTO.getIsDefault()) {
                UpdateWrapper<Addresses> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("user_id", userId)
                           .set("is_default", 0);
                update(updateWrapper);
            }
            
            // 创建新地址
            Addresses address = new Addresses();
            BeanUtils.copyProperties(addressCreateDTO, address);
            address.setUserId(userId);
            address.setIsDefault(addressCreateDTO.getIsDefault() != null && addressCreateDTO.getIsDefault() ? 1 : 0);
            address.setCreatedAt(new Date());
            address.setUpdatedAt(new Date());
            
            // 应用地址标准化
            address.setCampus(CampusValidator.standardizeCampus(address.getCampus()));
            address.setBuilding(BuildingValidator.standardizeBuilding(address.getBuilding()));
            address.setRoom(RoomValidator.standardizeRoom(address.getRoom()));
            log.info("地址标准化完成: {}-{}-{}", 
                    address.getCampus(), address.getBuilding(), address.getRoom());
            
            save(address);
            
            // 转换为响应DTO
            AddressResponseDTO responseDTO = new AddressResponseDTO();
            BeanUtils.copyProperties(address, responseDTO);
            responseDTO.setIsDefault(address.getIsDefault() == 1);
            
            log.info("添加地址成功: userId={}, addressId={}", userId, address.getAddressId());
            return responseDTO;
            
        } catch (Exception e) {
            log.error("添加地址异常: userId={}", userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public List<AddressResponseDTO> getUserAddresses(Integer userId) {
        try {
            QueryWrapper<Addresses> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId)
                       .orderByDesc("is_default")
                       .orderByDesc("created_at");
            
            List<Addresses> addresses = list(queryWrapper);
            
            return addresses.stream().map(address -> {
                AddressResponseDTO responseDTO = new AddressResponseDTO();
                BeanUtils.copyProperties(address, responseDTO);
                responseDTO.setIsDefault(address.getIsDefault() == 1);
                return responseDTO;
            }).collect(Collectors.toList());
            
        } catch (Exception e) {
            log.error("获取用户地址列表异常: userId={}", userId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public AddressResponseDTO updateAddress(Integer userId, Integer addressId, AddressUpdateDTO addressUpdateDTO) {
        try {
            // 检查地址是否存在且属于当前用户
            QueryWrapper<Addresses> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("address_id", addressId)
                       .eq("user_id", userId);
            
            Addresses address = getOne(queryWrapper);
            if (address == null) {
                throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND, "地址不存在");
            }
            
            // 验证更新的地址信息
            CampusValidator.validateCampus(addressUpdateDTO.getCampus());
            BuildingValidator.validateBuilding(addressUpdateDTO.getBuilding());
            RoomValidator.validateRoom(addressUpdateDTO.getRoom());
            
            // 如果设置为默认地址，先将其他地址设为非默认
            if (addressUpdateDTO.getIsDefault() != null && addressUpdateDTO.getIsDefault()) {
                UpdateWrapper<Addresses> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("user_id", userId)
                           .ne("address_id", addressId)
                           .set("is_default", 0);
                update(updateWrapper);
            }
            
            // 更新地址信息
            BeanUtils.copyProperties(addressUpdateDTO, address);
            address.setIsDefault(addressUpdateDTO.getIsDefault() != null && addressUpdateDTO.getIsDefault() ? 1 : 0);
            address.setUpdatedAt(new Date());
            
            // 应用地址标准化
            address.setCampus(CampusValidator.standardizeCampus(address.getCampus()));
            address.setBuilding(BuildingValidator.standardizeBuilding(address.getBuilding()));
            address.setRoom(RoomValidator.standardizeRoom(address.getRoom()));
            log.info("地址标准化完成: {}-{}-{}", 
                    address.getCampus(), address.getBuilding(), address.getRoom());
            
            updateById(address);
            
            // 转换为响应DTO
            AddressResponseDTO responseDTO = new AddressResponseDTO();
            BeanUtils.copyProperties(address, responseDTO);
            responseDTO.setIsDefault(address.getIsDefault() == 1);
            
            log.info("更新地址成功: userId={}, addressId={}", userId, addressId);
            return responseDTO;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新地址异常: userId={}, addressId={}", userId, addressId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public void deleteAddress(Integer userId, Integer addressId) {
        try {
            // 检查地址是否存在且属于当前用户
            QueryWrapper<Addresses> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("address_id", addressId)
                       .eq("user_id", userId);
            
            Addresses address = getOne(queryWrapper);
            if (address == null) {
                throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND, "地址不存在");
            }
            
            // 删除地址
            removeById(addressId);
            
            log.info("删除地址成功: userId={}, addressId={}", userId, addressId);
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除地址异常: userId={}, addressId={}", userId, addressId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }

    @Override
    public void setDefaultAddress(Integer addressId, Integer userId) {
        // 验证地址是否存在且属于当前用户
        Addresses address = getOne(new QueryWrapper<Addresses>()
                .eq("address_id", addressId)
                .eq("user_id", userId));
        
        if (address == null) {
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND, "地址不存在");
        }

        // 如果该地址已经是默认地址，直接返回
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            return;
        }

        // 先将该用户的所有地址设置为非默认
        update(new UpdateWrapper<Addresses>()
                .eq("user_id", userId)
                .set("is_default", 0));

        // 将指定地址设置为默认
         update(new UpdateWrapper<Addresses>()
                 .eq("address_id", addressId)
                 .eq("user_id", userId)
                 .set("is_default", 1));
     }

     @Override
     public List<String> getSupportedCampuses() {
         return CampusValidator.getSupportedCampuses();
     }
}




