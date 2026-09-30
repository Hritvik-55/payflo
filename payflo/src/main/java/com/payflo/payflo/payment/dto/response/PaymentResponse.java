package com.payflo.payflo.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.payflo.payflo.common.entity.Money;
import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.common.enums.PaymentStatus;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PaymentResponse(
    UUID id,
    UUID merchantId,
    UUID orderId,
    Money amount,
    PaymentStatus paymentStatus,
    PaymentMethod paymentMethod,
    Map<String, Object> methodDetails,
    String errorCode,
    String errorDescription,
    LocalDateTime capturedAt,
    LocalDateTime createdAt
) {
}
