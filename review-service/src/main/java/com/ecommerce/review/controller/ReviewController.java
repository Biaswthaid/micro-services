package com.ecommerce.review.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.review.domain.entity.Review;
import com.ecommerce.review.service.ReviewService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public Result<Void> createReview(@RequestParam Long userId,
                                     @RequestParam String orderNo,
                                     @RequestParam Long productId,
                                     @RequestParam @Min(value = 1) @Max(value = 5) Integer rating,
                                     @RequestParam(required = false) String content,
                                     @RequestParam List<String> imageUrls) {
        reviewService.createReview(userId, orderNo, productId, rating, content, imageUrls);
        return Result.success();
    }

    @GetMapping("/product/{productId}")
    public Result<List<Review>> getReviewsByProduct(@PathVariable Long productId) {
        return Result.success(reviewService.getReviewsByProductId(productId));
    }

    @GetMapping("/order/{orderNo}")
    public Result<List<Review>> getReviewsByOrder(@PathVariable String orderNo) {
        return Result.success(reviewService.getReviewsByOrderId(orderNo));
    }

    @PostMapping("/{reviewId}/like")
    public Result<Void> likeReview(@PathVariable Long reviewId) {
        reviewService.likeReview(reviewId);
        return Result.success();
    }
}
