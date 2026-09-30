package com.payflo.payflo.payment.gateway.dto;

import com.payflo.payflo.common.entity.Money;
import com.payflo.payflo.common.enums.PaymentMethod;

import java.util.Map;
import java.util.UUID;

public record PaymentRequest(
    UUID paymentId,
    UUID orderId,
    UUID merchantId,
    Money amount,
    PaymentMethod paymentMethod,
    Map<String, Object> methodDetails
) {
}
