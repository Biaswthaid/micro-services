package com.ecommerce.review.service;

import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.review.domain.entity.Review;
import com.ecommerce.review.domain.entity.ReviewImage;
import com.ecommerce.review.repository.ReviewImageRepository;
import com.ecommerce.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewImageRepository imageRepository;

    @Transactional
    public void createReview(Long userId, String orderNo, Long productId, 
                             Integer rating, String content, List<String> imageUrls) {
        // Verify order belongs to user
        Review existing = reviewRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Review>()
                .eq(Review::getOrderNo, orderNo)
        );
        if (existing != null) {
            throw new BusinessException("您已经对该订单进行过评价");
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setOrderNo(orderNo);
        review.setProductId(productId);
        review.setRating(rating);
        review.setContent(content);
        review.setAnonymous(0);
        review.setLikeCount(0);
        review.setStatus(1);
        reviewRepository.insert(review);

        // Save images
        if (imageUrls != null) {
            int sort = 0;
            for (String imageUrl : imageUrls) {
                ReviewImage image = new ReviewImage();
                image.setReviewId(review.getId());
                image.setImageUrl(imageUrl);
                image.setSort(sort++);
                imageRepository.insert(image);
            }
        }
    }

    public List<Review> getReviewsByProductId(Long productId) {
        return reviewRepository.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Review>()
                .eq(Review::getProductId, productId)
                .eq(Review::getStatus, 1)
                .orderByDesc(Review::getCreatedAt)
        );
    }

    public List<Review> getReviewsByOrderId(String orderNo) {
        return reviewRepository.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Review>()
                .eq(Review::getOrderNo, orderNo)
                .eq(Review::getStatus, 1)
        );
    }

    @Transactional
    public void likeReview(Long reviewId) {
        Review review = reviewRepository.selectById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        review.setLikeCount(review.getLikeCount() + 1);
        reviewRepository.updateById(review);
    }
}
