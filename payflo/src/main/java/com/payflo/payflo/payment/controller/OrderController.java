package com.payflo.payflo.payment.controller;

import com.payflo.payflo.payment.dto.request.CreateOrderRequest;
import com.payflo.payflo.payment.dto.response.OrderResponse;
import com.payflo.payflo.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    
    UUID merchantId = UUID.fromString("3c516a4c-844f-4def-8b68-fc9454be4974"); // ponytail: hardcoded until merchant auth context is wired in, replace with authenticated merchant lookup
    
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @Valid CreateOrderRequest request) {
        // Implementation for creating an order
        return ResponseEntity.status(201).body(orderService.createOrder(merchantId, request));
    }
}
