package com.ecommerce.user.service;

import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.common.core.result.ResultCode;
import com.ecommerce.user.domain.entity.User;
import com.ecommerce.user.domain.entity.UserAddress;
import com.ecommerce.user.dto.*;
import com.ecommerce.user.repository.UserRepository;
import com.ecommerce.user.repository.UserAddressRepository;
import com.ecommerce.common.core.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserAddressRepository addressRepository;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Long register(UserRegistrationRequest request) {
        if (userRepository.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())) != null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(1);

        userRepository.insert(user);
        return user.getId();
    }

    public LoginResponse login(UserLoginRequest request) {
        User user = userRepository.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        return LoginResponse.builder()
                .token(token)
                .username(user.getUsername())
                .nickname(user.getNickname())
                .build();
    }

    public List<UserAddress> getAddresses(Long userId) {
        return addressRepository.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId));
    }

    @Transactional
    public void addAddress(Long userId, UserAddress address) {
        address.setUserId(userId);
        addressRepository.insert(address);
    }

    @Transactional
    public void setDefaultAddress(Long addressId) {
        // Set all other addresses to not default
        addressRepository.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<UserAddress>()
                .set(UserAddress::getIsDefault, 0));
        
        // Set the target address to default
        UserAddress address = addressRepository.selectById(addressId);
        if (address == null) throw new BusinessException(ResultCode.NOT_FOUND, "地址不存在");
        
        address.setIsDefault(1);
        addressRepository.updateById(address);
    }
}
