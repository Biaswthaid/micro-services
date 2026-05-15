package com.ecommerce.cart.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.cart.domain.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CartItemRepository extends BaseMapper<CartItem> {
    List<CartItem> selectByUserId(@Param("userId") Long userId);
}
