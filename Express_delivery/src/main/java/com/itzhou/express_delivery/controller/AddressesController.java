package com.itzhou.express_delivery.controller;

import com.itzhou.express_delivery.common.Result;
import com.itzhou.express_delivery.dto.*;
import com.itzhou.express_delivery.service.AddressesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地址管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/addresses")
@Tag(name = "地址管理", description = "地址CRUD操作相关接口")
public class AddressesController {

    @Autowired
    private AddressesService addressesService;

    @PostMapping
    @Operation(
        summary = "添加收货地址",
        description = "用户添加新的收货地址",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Result<AddressResponseDTO> addAddress(
            @Valid @RequestBody AddressCreateDTO addressCreateDTO,
            Authentication authentication) {
        
        Integer userId = Integer.valueOf(authentication.getName());
        AddressResponseDTO responseDTO = addressesService.addAddress(userId, addressCreateDTO);
        return Result.success(responseDTO);
    }

    @GetMapping
    @Operation(
        summary = "获取用户地址列表",
        description = "获取当前用户的所有收货地址",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Result<List<AddressResponseDTO>> getUserAddresses(Authentication authentication) {
        
        Integer userId = Integer.valueOf(authentication.getName());
        List<AddressResponseDTO> addresses = addressesService.getUserAddresses(userId);
        return Result.success(addresses);
    }

    @PutMapping("/{addressId}")
    @Operation(
        summary = "更新地址信息",
        description = "更新指定地址的信息",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Result<AddressResponseDTO> updateAddress(
            @Parameter(description = "地址ID") @PathVariable Integer addressId,
            @Valid @RequestBody AddressUpdateDTO addressUpdateDTO,
            Authentication authentication) {
        
        Integer userId = Integer.valueOf(authentication.getName());
        AddressResponseDTO responseDTO = addressesService.updateAddress(userId, addressId, addressUpdateDTO);
        return Result.success(responseDTO);
    }

    @DeleteMapping("/{addressId}")
    @Operation(
        summary = "删除地址",
        description = "删除指定的收货地址",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Result<Void> deleteAddress(
            @Parameter(description = "地址ID") @PathVariable Integer addressId,
            Authentication authentication) {
        
        Integer userId = Integer.valueOf(authentication.getName());
        addressesService.deleteAddress(userId, addressId);
        return Result.success();
    }

    @PutMapping("/{addressId}/default")
    @Operation(
        summary = "设置默认地址",
        description = "将指定地址设置为默认收货地址",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public Result<Void> setDefaultAddress(
            @Parameter(description = "地址ID") @PathVariable Integer addressId,
            Authentication authentication) {
        
        Integer userId = Integer.valueOf(authentication.getName());
        addressesService.setDefaultAddress(addressId, userId);
        return Result.success();
    }

    @GetMapping("/campuses")
    @Operation(
        summary = "获取支持的校区列表",
        description = "获取系统支持的所有校区列表，用于地址选择"
    )
    public Result<List<String>> getSupportedCampuses() {
        List<String> campuses = addressesService.getSupportedCampuses();
        return Result.success(campuses);
    }
}
