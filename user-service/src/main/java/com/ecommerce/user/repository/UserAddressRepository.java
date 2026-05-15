package com.ecommerce.user.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.user.domain.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAddressRepository extends BaseMapper<UserAddress> {
}
