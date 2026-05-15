package com.ecommerce.product.service;

import com.ecommerce.product.domain.entity.*;
import com.ecommerce.product.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductSkuRepository skuRepository;
    private final CategoryRepository categoryRepository;

    public List<Category> getCategories() {
        return categoryRepository.selectList(null);
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Product>()
                .eq(Product::getCategoryId, categoryId)
                .eq(Product::getStatus, 1));
    }

    public Product getProductDetail(Long productId) {
        return productRepository.selectById(productId);
    }

    public List<ProductSku> getProductSkus(Long productId) {
        return skuRepository.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, productId)
                .eq(ProductSku::getStatus, 1));
    }
}
