package com.ecommerce.product.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.product.domain.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductRepository extends BaseMapper<Product> {
}
