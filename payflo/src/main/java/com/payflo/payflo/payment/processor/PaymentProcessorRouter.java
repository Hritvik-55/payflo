package com.payflo.payflo.payment.processor;

import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorRequest;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentProcessorRouter {
    private Map<PaymentMethod, PaymentProcessor> paymentProcessors;
    
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {
        PaymentProcessor processor = paymentProcessors.get(paymentProcessorRequest.paymentMethod());
        if (processor == null) {
            throw new IllegalArgumentException("No processor found for payment method: " + paymentProcessorRequest.paymentMethod());
        }
        return processor.charge(paymentProcessorRequest);
    }
}
