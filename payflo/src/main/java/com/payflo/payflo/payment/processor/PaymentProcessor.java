package com.payflo.payflo.payment.processor;

import com.payflo.payflo.payment.processor.dto.PaymentProcessorRequest;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;

public interface PaymentProcessor {
    
    PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest);
    
}
