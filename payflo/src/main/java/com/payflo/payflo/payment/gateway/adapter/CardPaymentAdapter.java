package com.payflo.payflo.payment.gateway.adapter;

import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.gateway.dto.PaymentResult;

import java.util.UUID;

public class CardPaymentAdapter implements PaymentAdapter {
    @Override
    public PaymentResult initiate(PaymentRequest request) {
        // Implementation for initiating card payment
        return null;
    }
    
    @Override
    public PaymentResult capture(UUID paymentId) {
        return null;
    }
}
