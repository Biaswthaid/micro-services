package com.ecommerce.product.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.product.domain.entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryRepository extends BaseMapper<Category> {
}
