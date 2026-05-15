package com.ecommerce.order.service;

import com.ecommerce.common.core.exception.BusinessException;
import com.ecommerce.order.constant.OrderStatus;
import com.ecommerce.order.domain.entity.*;
import com.ecommerce.order.dto.OrderCreateRequest;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.repository.OrderItemRepository;
import com.ecommerce.order.repository.OrderStatusLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final AtomicLong SEQUENCE = new AtomicLong(0);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusLogRepository statusLogRepository;

    @Transactional
    public Order createOrder(OrderCreateRequest request) {
        // Generate unique order number
        String orderNo = generateOrderNo();

        // Calculate total amount
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal payAmount = BigDecimal.ZERO;

        for (OrderCreateRequest.OrderItemRequest item : request.getItems()) {
            totalAmount = totalAmount.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        payAmount = totalAmount
            .add(request.getFreightAmount() != null ? request.getFreightAmount() : BigDecimal.ZERO)
            .subtract(request.getPromotionAmount() != null ? request.getPromotionAmount() : BigDecimal.ZERO);

        // Create order
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(request.getUserId());
        order.setTotalAmount(totalAmount);
        order.setPayAmount(payAmount);
        order.setFreightAmount(request.getFreightAmount() != null ? request.getFreightAmount() : BigDecimal.ZERO);
        order.setPromotionAmount(request.getPromotionAmount() != null ? request.getPromotionAmount() : BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setReceiverAddress(request.getReceiverAddress());
        order.setRemark(request.getRemark());
        orderRepository.insert(order);

        // Create order items
        for (OrderCreateRequest.OrderItemRequest item : request.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderNo(orderNo);
            orderItem.setProductId(item.getProductId());
            orderItem.setSkuId(item.getSkuId());
            orderItem.setPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setTotalAmount(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            orderItemRepository.insert(orderItem);
        }

        // Log status change
        OrderStatusLog statusLog = new OrderStatusLog();
        statusLog.setOrderId(order.getId());
        statusLog.setOrderNo(orderNo);
        statusLog.setNewStatus(OrderStatus.PENDING_PAYMENT);
        statusLog.setRemark("订单创建");
        statusLogRepository.insert(statusLog);

        return order;
    }

    public Order getOrder(Long orderId) {
        return orderRepository.selectById(orderId);
    }

    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Order>()
            .eq(Order::getUserId, userId)
            .orderByDesc(Order::getCreatedAt));
    }

    @Transactional
    public void confirmOrder(Long orderId, String transactionId) {
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BusinessException("订单状态不正确，无法确认支付");
        }

        order.setStatus(OrderStatus.PAID);
        order.setPayTime(LocalDateTime.now());
        orderRepository.updateById(order);

        // Log status change
        OrderStatusLog statusLog = new OrderStatusLog();
        statusLog.setOrderId(orderId);
        statusLog.setOrderNo(order.getOrderNo());
        statusLog.setOldStatus(OrderStatus.PENDING_PAYMENT);
        statusLog.setNewStatus(OrderStatus.PAID);
        statusLog.setRemark("支付成功");
        statusLogRepository.insert(statusLog);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("订单已取消");
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.updateById(order); // MyBatis Plus will auto-update updatedAt

        // Log status change
        OrderStatusLog statusLog = new OrderStatusLog();
        statusLog.setOrderId(orderId);
        statusLog.setOrderNo(order.getOrderNo());
        statusLog.setNewStatus(OrderStatus.CANCELLED);
        statusLog.setRemark("订单取消");
        statusLogRepository.insert(statusLog);
    }

    private String generateOrderNo() {
        String datePrefix = LocalDateTime.now().format(DATE_FORMATTER);
        long seq = SEQUENCE.incrementAndGet();
        if (seq > 9999) {
            SEQUENCE.set(0);
        }
        String orderNo = String.format("ORD%s%04d", datePrefix, seq);
        log.debug("生成订单号：{}", orderNo);
        return orderNo;
    }
}
