package com.ecommerce.cart.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.cart.dto.CartAddRequest;
import com.ecommerce.cart.dto.CartItemVO;
import com.ecommerce.cart.service.CartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/user/{userId}")
    public Result<List<CartItemVO>> getCartItems(@PathVariable Long userId) {
        return Result.success(cartService.getCartItems(userId));
    }

    @PostMapping("/user/{userId}/items")
    public Result<CartItemVO> addItem(@PathVariable Long userId, @Valid @RequestBody CartAddRequest request) {
        return Result.success(cartService.addItem(userId, request));
    }

    @PutMapping("/user/{userId}/items")
    public Result<Void> updateQuantity(@PathVariable Long userId,
                                       @RequestParam @NotNull Long productId,
                                       @RequestParam @NotNull Long skuId,
                                       @RequestParam @Min(value = 1, message = "数量必须大于 0") Integer quantity) {
        cartService.updateQuantity(userId, productId, skuId, quantity);
        return Result.success();
    }

    @DeleteMapping("/user/{userId}/items")
    public Result<Void> deleteItem(@PathVariable Long userId,
                                   @RequestParam @NotNull Long productId,
                                   @RequestParam @NotNull Long skuId) {
        cartService.deleteItem(userId, productId, skuId);
        return Result.success();
    }

    @PutMapping("/user/{userId}/items/check")
    public Result<Void> checkItem(@PathVariable Long userId,
                                  @RequestParam @NotNull Long productId,
                                  @RequestParam @NotNull Long skuId,
                                  @RequestParam @NotNull Integer checked) {
        cartService.checkItem(userId, productId, skuId, checked);
        return Result.success();
    }
}
