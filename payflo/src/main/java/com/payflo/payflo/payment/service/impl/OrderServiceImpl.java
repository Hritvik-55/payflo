package com.payflo.payflo.payment.service.impl;

import com.payflo.payflo.common.enums.OrderStatus;
import com.payflo.payflo.common.exception.BusinessRuleViolationException;
import com.payflo.payflo.common.exception.DuplicateResourceException;
import com.payflo.payflo.common.exception.ResourceNotFoundException;
import com.payflo.payflo.payment.dto.response.PaymentResponse;
import com.payflo.payflo.payment.dto.request.CreateOrderRequest;
import com.payflo.payflo.payment.dto.response.OrderResponse;
import com.payflo.payflo.payment.entity.OrderRecord;
import com.payflo.payflo.payment.entity.Payment;
import com.payflo.payflo.payment.mapper.OrderMapper;
import com.payflo.payflo.payment.mapper.PaymentMapper;
import com.payflo.payflo.payment.repository.OrderRepository;
import com.payflo.payflo.payment.repository.PaymentRepository;
import com.payflo.payflo.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    @Value("${payment.order.default-expiration-minutes:30}")
    private int DEFAULT_ORDER_EXPIRATION_MINUTES; // Default expiration time for orders in minutes
    @Override
    @Transactional
    public OrderResponse createOrder(UUID merchantId, CreateOrderRequest request) {
        if(request.receipt() != null && orderRepository.existsByMerchantIdAndReceipt(merchantId, request.receipt())) {
            throw new DuplicateResourceException("ORDER_RECEIPT_DUPLICATE","An order with the same receipt already exists for this merchant.");
        
        }
        
        OrderRecord order = OrderRecord.builder()
                .merchantId(merchantId)
                .amount(request.amount())
                .receipt(request.receipt())
                .notes(request.notes())
                .orderStatus(OrderStatus.CREATED)
                .expiresAt(request.expiresAt() != null ? request.expiresAt() : LocalDateTime.now().plusMinutes(DEFAULT_ORDER_EXPIRATION_MINUTES))
                .build();
        order = orderRepository.save(order);
         // TODO: Publish Kafka event about order creation

        return orderMapper.toResponse(order);
    }
    
    @Override
    @Transactional
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(UUID merchantId, UUID orderId) {
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        if(order.getOrderStatus() == OrderStatus.CANCELLED || order.getOrderStatus() == OrderStatus.PAID) {
            throw new BusinessRuleViolationException("ORDER_CANNOT_CANCEL", "Cannot cancel an order with status " + order.getOrderStatus().name());
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        order = orderRepository.save(order);
        return orderMapper.toResponse(order);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> listPayments(UUID merchantId, UUID orderId) {
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        List<Payment> paymentList = paymentRepository.findByOrderRecord_Id(orderId); // Fetch payments for the order without filtering by merchantId since the order already belongs to the merchant
        return paymentMapper.toResponseList(paymentList);
    }
}
