package com.payflo.payflo.payment.processor.dto;

import com.payflo.payflo.common.entity.Money;
import com.payflo.payflo.common.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;

public record PaymentProcessorRequest(
        UUID processingId,
        UUID paymentId,
        PaymentMethod paymentMethod,
        Money amount,
        String pan,
        String expiry,
        Map<String, Object> methodDetails
) {
    public static PaymentProcessorRequest cardPaymentRequest(UUID paymentId, String pan, String expiry, Money amount, Map<String, Object> methodDetails) {
        return new PaymentProcessorRequest(UUID.randomUUID(), paymentId, PaymentMethod.CARD, amount, pan, expiry, methodDetails);
    }

    public static PaymentProcessorRequest nonCardPaymentRequest(UUID paymentId, PaymentMethod paymentMethod, Money amount, Map<String, Object> methodDetails) {
        return new PaymentProcessorRequest(UUID.randomUUID(), paymentId, paymentMethod, amount, null, null, methodDetails);
    }
}
