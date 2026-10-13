package com.payflo.payflo.payment.gateway;

import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.gateway.dto.PaymentResult;

import java.util.UUID;

public interface PaymentAdapter {
    
    PaymentResult initiate(PaymentRequest request);
    
    PaymentResult capture(UUID paymentId);
}
