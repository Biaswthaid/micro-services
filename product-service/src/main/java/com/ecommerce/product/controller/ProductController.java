package com.ecommerce.product.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.product.domain.entity.*;
import com.ecommerce.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/categories")
    public Result<List<Category>> getCategories() {
        return Result.success(productService.getCategories());
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<Product>> getProductsByCategory(@PathVariable Long categoryId) {
        return Result.success(productService.getProductsByCategory(categoryId));
    }

    @GetMapping("/{productId}")
    public Result<Product> getProductDetail(@PathVariable Long productId) {
        return Result.success(productService.getProductDetail(productId));
    }

    @GetMapping("/{productId}/skus")
    public Result<List<ProductSku>> getProductSkus(@PathVariable Long productId) {
        return Result.success(productService.getProductSkus(productId));
    }
}
