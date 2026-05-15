package com.ecommerce.payment.service;

import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.payment.constant.PaymentChannel;
import com.ecommerce.payment.constant.PaymentStatus;
import com.ecommerce.payment.domain.entity.Payment;
import com.ecommerce.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Transactional
    public Payment createPayment(Long userId, String orderNo, java.math.BigDecimal amount, String channel) {
        if (!PaymentChannel.ALIPAY.equals(channel) && !PaymentChannel.WECHAT.equals(channel)) {
            throw new BusinessException("不支持的支付渠道");
        }

        String paymentNo = "PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = new Payment();
        payment.setPaymentNo(paymentNo);
        payment.setOrderNo(orderNo);
        payment.setUserId(userId);
        payment.setAmount(amount);
        payment.setChannel(channel);
        payment.setStatus(PaymentStatus.PENDING);

        paymentRepository.insert(payment);
        return payment;
    }

    @Transactional
    public Payment confirmPayment(String orderNo, String transactionId) {
        Payment payment = paymentRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderNo, orderNo)
        );

        if (payment == null) {
            throw new BusinessException("支付单不存在");
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessException("支付单状态不正确");
        }

        payment.setStatus(PaymentStatus.PAID);
        payment.setTransactionId(transactionId);
        payment.setPayTime(LocalDateTime.now());
        paymentRepository.updateById(payment);

        return payment;
    }

    public Payment getPaymentByOrderNo(String orderNo) {
        return paymentRepository.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Payment>()
                .eq(Payment::getOrderNo, orderNo)
        );
    }
}
