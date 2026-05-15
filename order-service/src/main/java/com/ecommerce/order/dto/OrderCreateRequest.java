package com.ecommerce.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderCreateRequest {
    @NotNull(message = "用户 ID 不能为空")
    private Long userId;

    @NotEmpty(message = "订单明细不能为空")
    private List<OrderItemRequest> items;

    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    private String receiverPhone;

    @NotBlank(message = "收货地址不能为空")
    private String receiverAddress;

    private BigDecimal freightAmount;
    private BigDecimal promotionAmount;
    private String remark;

    @Data
    public static class OrderItemRequest {
        @NotNull(message = "商品 ID 不能为空")
        private Long productId;

        @NotNull(message = "SKU ID 不能为空")
        private Long skuId;

        @NotNull(message = "单价不能为空")
        private java.math.BigDecimal price;

        @NotNull(message = "数量不能为空")
        @Min(value = 1, message = "数量必须大于等于 1")
        private Integer quantity;
    }
}
