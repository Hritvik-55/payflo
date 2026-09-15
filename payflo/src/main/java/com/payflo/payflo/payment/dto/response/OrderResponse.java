package com.payflo.payflo.payment.dto.response;

import com.payflo.payflo.common.entity.Money;
import com.payflo.payflo.common.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record OrderResponse (
        UUID id,
        UUID merchantId,
        String receipt,
        Money amount,
        OrderStatus orderStatus,
        Integer attempts,
        Map<String,Object> notes,
        LocalDateTime createdAt,
        LocalDateTime expiresAt
        

) {
}
