package com.ecommerce.cart.service;

import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.common.core.result.ResultCode;
import com.ecommerce.cart.domain.entity.CartItem;
import com.ecommerce.cart.dto.CartAddRequest;
import com.ecommerce.cart.dto.CartItemVO;
import com.ecommerce.cart.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;

    public List<CartItemVO> getCartItems(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "用户 ID 不能为空");
        }
        log.info("查询用户 {} 的购物车", userId);
        List<CartItem> items = cartItemRepository.selectByUserId(userId);
        List<CartItemVO> vos = new ArrayList<>();
        for (CartItem item : items) {
            CartItemVO vo = new CartItemVO();
            vo.setCartItemId(item.getId());
            vo.setProductId(item.getProductId());
            vo.setSkuId(item.getSkuId());
            vo.setQuantity(item.getQuantity());
            vo.setChecked(item.getChecked());
            // TODO: Get price from product service via Feign
            vo.setTotalPrice(0.0);
            vos.add(vo);
        }
        return vos;
    }

    @Transactional
    public CartItemVO addItem(Long userId, CartAddRequest request) {
        log.info("用户 {} 添加商品到购物车：productId={}, skuId={}, quantity={}",
                userId, request.getProductId(), request.getSkuId(), request.getQuantity());

        CartItem existing = cartItemRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, request.getProductId())
                .eq(CartItem::getSkuId, request.getSkuId()));

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.getQuantity());
            cartItemRepository.updateById(existing);
            log.info("商品已存在于购物车，数量已更新：{}", existing.getQuantity());
            return buildVO(existing);
        }

        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setProductId(request.getProductId());
        item.setSkuId(request.getSkuId());
        item.setQuantity(request.getQuantity());
        item.setChecked(1);
        cartItemRepository.insert(item);
        log.info("新商品已添加到购物车：itemId={}", item.getId());
        return buildVO(item);
    }

    @Transactional
    public void updateQuantity(Long userId, Long productId, Long skuId, Integer quantity) {
        if (userId == null || productId == null || skuId == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "参数不能为空");
        }
        CartItem item = cartItemRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId)
                .eq(CartItem::getSkuId, skuId));

        if (item == null) {
            log.warn("购物车项不存在：userId={}, productId={}, skuId={}", userId, productId, skuId);
            throw new BusinessException(ResultCode.NOT_FOUND, "购物车项不存在");
        }

        if (quantity <= 0) {
            log.info("数量小于等于 0，删除购物车项：itemId={}", item.getId());
            cartItemRepository.deleteById(item.getId());
        } else {
            item.setQuantity(quantity);
            cartItemRepository.updateById(item);
            log.info("更新购物车项数量：itemId={}, newQuantity={}", item.getId(), quantity);
        }
    }

    @Transactional
    public void deleteItem(Long userId, Long productId, Long skuId) {
        cartItemRepository.delete(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId)
                .eq(CartItem::getSkuId, skuId));
    }

    @Transactional
    public void checkItem(Long userId, Long productId, Long skuId, Integer checked) {
        CartItem item = cartItemRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId)
                .eq(CartItem::getSkuId, skuId));

        if (item != null) {
            item.setChecked(checked);
            cartItemRepository.updateById(item);
        }
    }

    private CartItemVO buildVO(CartItem item) {
        return CartItemVO.builder()
            .cartItemId(item.getId())
            .productId(item.getProductId())
            .skuId(item.getSkuId())
            .quantity(item.getQuantity())
            .checked(item.getChecked())
            .build();
    }
}
