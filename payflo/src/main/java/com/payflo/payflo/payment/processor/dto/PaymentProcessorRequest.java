package com.payflo.payflo.payment.processor.dto;

import com.payflo.payflo.common.entity.Money;
import com.payflo.payflo.common.enums.PaymentMethod;

import java.util.Map;

public record PaymentProcessorRequest(
        PaymentMethod paymentMethod,
        Money amount,
        String pan,
        String expiry,
        Map<String, Object> methodDetails
) {
}
