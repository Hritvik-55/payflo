package com.payflo.payflo.payment.controller;

import com.payflo.payflo.payment.dto.request.PaymentInitRequest;
import com.payflo.payflo.payment.dto.response.PaymentResponse;
import com.payflo.payflo.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequestMapping("/api/v1/payments")
@RestController
@RequiredArgsConstructor
public class PaymentController {

    private  final PaymentService paymentService;
    UUID merchantId = UUID.fromString("3c516a4c-844f-4def-8b68-fc9454be4974"); // ponytail: hardcoded until merchant auth context is wired in, replace with authenticated merchant lookup
    
    @PostMapping
    public ResponseEntity<PaymentResponse> initiatePayment(@Valid @RequestBody PaymentInitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.initiatePayment(merchantId, request));
    }
    
    @PostMapping("{paymentId}/capture")
    public ResponseEntity<PaymentResponse> capturePayment(@PathVariable UUID paymentId) {
        return ResponseEntity.ok(paymentService.capturePayment(merchantId, paymentId));
    }
}
