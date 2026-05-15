package com.ecommerce.payment.controller;

import com.ecommerce.common.core.result.Result;
import com.ecommerce.payment.domain.entity.Payment;
import com.ecommerce.payment.service.PaymentService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public Result<Payment> createPayment(@RequestBody PaymentRequest request) {
        return Result.success(paymentService.createPayment(
            request.getUserId(),
            request.getOrderNo(),
            request.getAmount(),
            request.getChannel()
        ));
    }

    @PostMapping("/confirm")
    public Result<Payment> confirmPayment(
            @RequestParam String orderNo,
            @RequestParam String transactionId) {
        return Result.success(paymentService.confirmPayment(orderNo, transactionId));
    }

    @GetMapping("/order/{orderNo}")
    public Result<Payment> getPaymentByOrderNo(@PathVariable String orderNo) {
        return Result.success(paymentService.getPaymentByOrderNo(orderNo));
    }

    @lombok.Data
    public static class PaymentRequest {
        @NotNull
        private Long userId;
        @NotNull
        private String orderNo;
        @NotNull
        private BigDecimal amount;
        @NotNull
        private String channel;
    }
}
