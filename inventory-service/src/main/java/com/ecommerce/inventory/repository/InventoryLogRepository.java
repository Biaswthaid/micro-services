package com.ecommerce.inventory.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.inventory.domain.entity.InventoryLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InventoryLogRepository extends BaseMapper<InventoryLog> {
}
