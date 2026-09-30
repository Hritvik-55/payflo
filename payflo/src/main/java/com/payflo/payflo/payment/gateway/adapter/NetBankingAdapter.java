package com.payflo.payflo.payment.gateway.adapter;

import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.gateway.dto.PaymentResult;

public class NetBankingAdapter implements PaymentAdapter {
    @Override
    public PaymentResult initiate(PaymentRequest request) {
        // Implementation for initiating net banking payment
        return null;
    }
}
