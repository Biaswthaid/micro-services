package com.ecommerce.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.entity.UserAddress;

import java.util.List;

/**
 * 用户地址服务接口
 */
public interface UserAddressService extends IService<UserAddress> {
    
    /**
     * 添加地址
     */
    Long addAddress(Long userId, AddressRequest request);
    
    /**
     * 更新地址
     */
    void updateAddress(Long userId, AddressRequest request);
    
    /**
     * 删除地址
     */
    void deleteAddress(Long userId, Long addressId);
    
    /**
     * 获取用户地址列表
     */
    List<UserAddress> getUserAddresses(Long userId);
    
    /**
     * 获取默认地址
     */
    UserAddress getDefaultAddress(Long userId);
    
    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long userId, Long addressId);
}
