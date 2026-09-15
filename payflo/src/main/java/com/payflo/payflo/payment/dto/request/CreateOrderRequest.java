package com.payflo.payflo.payment.dto.request;

import com.payflo.payflo.common.entity.Money;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Map;

public record CreateOrderRequest(
        @NotNull(message = "Amount is required")
        Money amount,
        @Size(max = 100, message = "Receipt must be at most 100 characters")
        String receipt, // order-id (known to merchant) for reconciliation
        Map<String, Object> notes,
        LocalDateTime expiresAt
) {
}
