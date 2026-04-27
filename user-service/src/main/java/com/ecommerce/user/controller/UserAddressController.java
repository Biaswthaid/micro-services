package com.ecommerce.user.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.entity.UserAddress;
import com.ecommerce.user.service.UserAddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户地址控制器
 */
@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class UserAddressController {
    
    private final UserAddressService userAddressService;
    
    /**
     * 添加地址
     */
    @PostMapping("/add")
    public Result<Long> addAddress(@RequestParam Long userId, @Valid @RequestBody AddressRequest request) {
        Long addressId = userAddressService.addAddress(userId, request);
        return Result.success("添加成功", addressId);
    }
    
    /**
     * 更新地址
     */
    @PutMapping("/update")
    public Result<Void> updateAddress(@RequestParam Long userId, @Valid @RequestBody AddressRequest request) {
        userAddressService.updateAddress(userId, request);
        return Result.success("更新成功", null);
    }
    
    /**
     * 删除地址
     */
    @DeleteMapping("/delete/{addressId}")
    public Result<Void> deleteAddress(@RequestParam Long userId, @PathVariable Long addressId) {
        userAddressService.deleteAddress(userId, addressId);
        return Result.success("删除成功", null);
    }
    
    /**
     * 获取地址列表
     */
    @GetMapping("/list")
    public Result<List<UserAddress>> getAddressList(@RequestParam Long userId) {
        List<UserAddress> addresses = userAddressService.getUserAddresses(userId);
        return Result.success(addresses);
    }
    
    /**
     * 获取默认地址
     */
    @GetMapping("/default")
    public Result<UserAddress> getDefaultAddress(@RequestParam Long userId) {
        UserAddress address = userAddressService.getDefaultAddress(userId);
        return Result.success(address);
    }
    
    /**
     * 设置默认地址
     */
    @PutMapping("/setDefault/{addressId}")
    public Result<Void> setDefaultAddress(@RequestParam Long userId, @PathVariable Long addressId) {
        userAddressService.setDefaultAddress(userId, addressId);
        return Result.success("设置成功", null);
    }
}
