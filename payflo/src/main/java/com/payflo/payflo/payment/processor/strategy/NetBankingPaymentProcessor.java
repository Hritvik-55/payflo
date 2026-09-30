package com.payflo.payflo.payment.processor.strategy;

import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.processor.PaymentProcessor;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorRequest;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;

public class NetBankingPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {
        return null;
    }
}
