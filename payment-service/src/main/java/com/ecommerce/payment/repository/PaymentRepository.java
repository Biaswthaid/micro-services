package com.ecommerce.payment.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.payment.domain.entity.Payment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PaymentRepository extends BaseMapper<Payment> {
}
