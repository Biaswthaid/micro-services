package com.ecommerce.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartAddRequest {
    @NotNull(message = "商品 ID 不能为空")
    private Long productId;
    
    @NotNull(message = "SKU ID 不能为空")
    private Long skuId;
    
    @Min(value = 1, message = "数量必须大于 0")
    private Integer quantity;
}
