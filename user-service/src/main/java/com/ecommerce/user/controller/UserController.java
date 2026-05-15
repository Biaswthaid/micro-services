package com.ecommerce.user.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.user.domain.entity.UserAddress;
import com.ecommerce.user.dto.*;
import com.ecommerce.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<Long> register(@Valid @RequestBody UserRegistrationRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        return Result.success(userService.login(request));
    }

    @GetMapping("/{userId}/addresses")
    public Result<List<UserAddress>> getAddresses(@PathVariable Long userId) {
        return Result.success(userService.getAddresses(userId));
    }

    @PostMapping("/{userId}/addresses")
    public Result<Void> addAddress(@PathVariable Long userId, @RequestBody UserAddress address) {
        userService.addAddress(userId, address);
        return Result.success();
    }

    @PutMapping("/addresses/{addressId}/default")
    public Result<Void> setDefaultAddress(@PathVariable Long addressId) {
        userService.setDefaultAddress(addressId);
        return Result.success();
    }
}
