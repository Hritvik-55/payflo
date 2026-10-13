package com.payflo.payflo.payment.gateway.adapter;

import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.gateway.dto.PaymentResult;
import com.payflo.payflo.payment.processor.PaymentProcessorRouter;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorRequest;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class NetBankingAdapter implements PaymentAdapter {
    
    private final PaymentProcessorRouter paymentProcessorRouter;
    @Override
    public PaymentResult initiate(PaymentRequest request) {
        // Implementation for initiating net banking payment
        log.info("Initiate payment with net banking adapter for request: {}", request);
        try {
            PaymentProcessorRequest processorRequest = PaymentProcessorRequest.nonCardPaymentRequest(
                    request.paymentId(),
                    PaymentMethod.NETBANKING,
                    request.amount(),
                    request.methodDetails()
            );
            
            PaymentProcessorResponse processorResponse = paymentProcessorRouter.charge(processorRequest);
            
            return switch (processorResponse) {
                case PaymentProcessorResponse.Failure failure -> new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
                case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.processorRef());
                case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            };
        }
        catch (Exception e) {
            log.warn("Error initiating payment with net banking adapter for request: {}", request, e);
            return new PaymentResult.Failure("NETBANKING_ERROR", "An error occurred while processing the net banking payment.");
        }
        
    }
    
    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("NBK_REF");
    }
}
