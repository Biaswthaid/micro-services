package com.ecommerce.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.user.dto.AddressRequest;
import com.ecommerce.user.entity.UserAddress;
import com.ecommerce.user.mapper.UserAddressMapper;
import com.ecommerce.user.service.UserAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户地址服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements UserAddressService {
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addAddress(Long userId, AddressRequest request) {
        // 1. 检查地址数量限制（最多20个）
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId);
        long count = this.count(wrapper);
        if (count >= 20) {
            throw new BusinessException("地址数量已达上限（最多20个）");
        }
        
        // 2. 如果是第一个地址或设置为默认地址
        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(request, address);
        address.setUserId(userId);
        
        if (count == 0 || (request.getIsDefault() != null && request.getIsDefault() == 1)) {
            address.setIsDefault(1);
            // 取消其他地址的默认状态
            cancelAllDefaultAddresses(userId);
        } else {
            address.setIsDefault(0);
        }
        
        // 3. 保存地址
        this.save(address);
        
        log.info("用户 {} 添加地址成功: {}", userId, address.getId());
        return address.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, AddressRequest request) {
        if (request.getId() == null) {
            throw new BusinessException("地址ID不能为空");
        }
        
        // 1. 验证地址归属
        UserAddress existingAddress = this.getById(request.getId());
        if (existingAddress == null) {
            throw new BusinessException("地址不存在");
        }
        if (!existingAddress.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此地址");
        }
        
        // 2. 更新地址信息
        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(request, address);
        address.setUserId(userId);
        
        // 3. 如果设置为默认地址
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            cancelAllDefaultAddresses(userId);
            address.setIsDefault(1);
        }
        
        this.updateById(address);
        
        log.info("用户 {} 更新地址成功: {}", userId, request.getId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long addressId) {
        // 1. 验证地址归属
        UserAddress address = this.getById(addressId);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此地址");
        }
        
        // 2. 删除地址
        this.removeById(addressId);
        
        // 3. 如果删除的是默认地址，设置新的默认地址
        if (address.getIsDefault() == 1) {
            LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserAddress::getUserId, userId)
                   .orderByDesc(UserAddress::getCreatedAt)
                   .last("LIMIT 1");
            UserAddress newDefault = this.getOne(wrapper);
            if (newDefault != null) {
                newDefault.setIsDefault(1);
                this.updateById(newDefault);
            }
        }
        
        log.info("用户 {} 删除地址成功: {}", userId, addressId);
    }
    
    @Override
    public List<UserAddress> getUserAddresses(Long userId) {
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId)
               .orderByDesc(UserAddress::getIsDefault)
               .orderByDesc(UserAddress::getCreatedAt);
        return this.list(wrapper);
    }
    
    @Override
    public UserAddress getDefaultAddress(Long userId) {
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId)
               .eq(UserAddress::getIsDefault, 1);
        return this.getOne(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        // 1. 验证地址归属
        UserAddress address = this.getById(addressId);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此地址");
        }
        
        // 2. 取消所有默认地址
        cancelAllDefaultAddresses(userId);
        
        // 3. 设置新的默认地址
        address.setIsDefault(1);
        this.updateById(address);
        
        log.info("用户 {} 设置默认地址成功: {}", userId, addressId);
    }
    
    /**
     * 取消用户的所有默认地址
     */
    private void cancelAllDefaultAddresses(Long userId) {
        LambdaUpdateWrapper<UserAddress> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId)
               .set(UserAddress::getIsDefault, 0);
        this.update(wrapper);
    }
}
