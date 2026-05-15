package com.ecommerce.review.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.review.domain.entity.ReviewImage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReviewImageRepository extends BaseMapper<ReviewImage> {
}
