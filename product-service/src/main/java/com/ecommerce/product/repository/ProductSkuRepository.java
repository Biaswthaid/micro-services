package com.ecommerce.product.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.product.domain.entity.ProductSku;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductSkuRepository extends BaseMapper<ProductSku> {
}
