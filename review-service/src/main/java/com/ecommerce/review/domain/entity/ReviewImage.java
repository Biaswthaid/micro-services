package com.ecommerce.review.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("review_images")
public class ReviewImage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reviewId;
    private String imageUrl;
    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
