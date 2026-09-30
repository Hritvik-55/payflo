package com.payflo.payflo.payment.gateway;

import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.gateway.dto.PaymentResult;

public interface PaymentAdapter {
    
    PaymentResult initiate(PaymentRequest request);
}
