package com.ecommerce.order.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.order.domain.entity.Order;
import com.ecommerce.order.dto.OrderCreateRequest;
import com.ecommerce.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<Order> createOrder(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.createOrder(request));
    }

    @GetMapping("/{orderId}")
    public Result<Order> getOrder(@PathVariable Long orderId) {
        return Result.success(orderService.getOrder(orderId));
    }

    @GetMapping("/user/{userId}")
    public Result<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        return Result.success(orderService.getOrdersByUser(userId));
    }

    @PostMapping("/{orderId}/confirm")
    public Result<Void> confirmOrder(@PathVariable Long orderId,
                                     @RequestBody Map<String, String> body) {
        String transactionId = body.get("transactionId");
        orderService.confirmOrder(orderId, transactionId);
        return Result.success();
    }

    @PostMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return Result.success();
    }
}
