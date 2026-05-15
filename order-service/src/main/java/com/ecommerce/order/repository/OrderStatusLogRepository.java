package com.ecommerce.order.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.order.domain.entity.OrderStatusLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderStatusLogRepository extends BaseMapper<OrderStatusLog> {
}
