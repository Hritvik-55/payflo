package com.payflo.payflo.payment.dto.request;

import com.payflo.payflo.common.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.UUID;

public record PaymentInitRequest(
        @NotNull(message = "Order ID is required")
        UUID orderId,
        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,
        Map<String, Object> methodDetails
        
) {
}
