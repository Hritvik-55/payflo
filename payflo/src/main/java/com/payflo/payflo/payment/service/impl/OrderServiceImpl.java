package com.payflo.payflo.payment.service.impl;

import com.payflo.payflo.common.enums.OrderStatus;
import com.payflo.payflo.common.exception.DuplicateResourceException;
import com.payflo.payflo.payment.dto.request.CreateOrderRequest;
import com.payflo.payflo.payment.dto.response.OrderResponse;
import com.payflo.payflo.payment.entity.OrderRecord;
import com.payflo.payflo.payment.repository.OrderRepository;
import com.payflo.payflo.payment.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    @Value("${payment.order.default-expiration-minutes:30}")
    private int DEFAULT_ORDER_EXPIRATION_MINUTES; // Default expiration time for orders in minutes
    @Override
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
        
        return new OrderResponse(
                order.getId(),
                order.getMerchantId(),
                order.getReceipt(),
                order.getAmount(),
                order.getOrderStatus(),
                order.getAttempts(),
                order.getNotes(),
                null,
                order.getExpiresAt()
        );
    }
}
