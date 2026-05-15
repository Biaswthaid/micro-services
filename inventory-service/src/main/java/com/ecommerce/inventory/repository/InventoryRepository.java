package com.ecommerce.inventory.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.inventory.domain.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InventoryRepository extends BaseMapper<Inventory> {
    boolean tryLockStock(@Param("productId") Long productId, @Param("skuId") Long skuId, @Param("quantity") Integer quantity, @Param("version") Integer version);
    boolean unlockStock(@Param("productId") Long productId, @Param("skuId") Long skuId, @Param("quantity") Integer quantity, @Param("version") Integer version);
    boolean restoreStockQuantity(@Param("productId") Long productId, @Param("skuId") Long skuId, @Param("quantity") Integer quantity, @Param("version") Integer version);
}
