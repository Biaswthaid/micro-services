package com.ecommerce.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemVO {
    private Long cartItemId;
    private Long productId;
    private String productName;
    private String productImage;
    private Long skuId;
    private String skuSpecs;
    private String skuImage;
    private Double price;
    private Integer quantity;
    private Integer checked;
    private Double totalPrice;
}
