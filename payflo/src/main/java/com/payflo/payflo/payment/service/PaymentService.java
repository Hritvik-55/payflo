package com.payflo.payflo.payment.service;

import com.payflo.payflo.payment.dto.request.PaymentInitRequest;
import com.payflo.payflo.payment.dto.response.PaymentResponse;

import java.util.UUID;

public interface PaymentService {
    
    PaymentResponse initiatePayment(UUID merchantId, PaymentInitRequest request);
    
    PaymentResponse capturePayment(UUID merchantId, UUID paymentId);
}
