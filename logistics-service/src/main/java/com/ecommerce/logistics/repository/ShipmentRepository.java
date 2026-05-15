package com.ecommerce.logistics.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.logistics.domain.entity.Shipment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShipmentRepository extends BaseMapper<Shipment> {
}
