package com.payflo.payflo.payment.service;

import com.payflo.payflo.payment.dto.response.PaymentResponse;
import com.payflo.payflo.payment.dto.request.CreateOrderRequest;
import com.payflo.payflo.payment.dto.response.OrderResponse;

import java.util.List;
import java.util.UUID;

public interface OrderService {
    OrderResponse createOrder(UUID merchantId, CreateOrderRequest request);
    
    OrderResponse getById(UUID merchantId, UUID orderId);
    
    OrderResponse cancelOrder(UUID merchantId, UUID orderId);
    
    List<PaymentResponse> listPayments(UUID merchantId, UUID orderId);
}
