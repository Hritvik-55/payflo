package com.payflo.payflo.payment.gateway;

import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.gateway.dto.PaymentResult;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentGatewayRouter {
    private final Map<PaymentMethod, PaymentAdapter> adapters;
    
    public PaymentResult initiate(PaymentRequest request) {
        PaymentAdapter adapter = adapters.get(request.paymentMethod());
        if (adapter == null) {
            throw new IllegalArgumentException("No adapter found for payment method: " + request.paymentMethod());
        }
        return adapter.initiate(request);
    }
    
    public PaymentResult capture(PaymentMethod paymentMethod, UUID paymentId) {
        PaymentAdapter adapter = adapters.get(paymentMethod);
        if (adapter == null) {
            throw new IllegalArgumentException("No adapter found for payment method: " + paymentMethod);
        }
        return adapter.capture(paymentId);
    }
    
}
