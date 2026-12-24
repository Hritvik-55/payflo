package com.payflo.payflo.payment.gateway.adapter;

import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.gateway.dto.PaymentResult;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;
import com.payflo.payflo.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;
@Component
@RequiredArgsConstructor
public class CardPaymentAdapter implements PaymentAdapter {
    private final VaultService vaultService;
    
    @Override
    public PaymentResult initiate(PaymentRequest request) {
        // Implementation for initiating card payment
        String token =(String) request.methodDetails().get("token");
        
        PaymentProcessorResponse response = vaultService.charge(
                request.paymentId(), token, request.amount(), request.methodDetails()
        );
        return switch (response){
            case PaymentProcessorResponse.Success success -> new PaymentResult.Success(success.bankReference());
            case PaymentProcessorResponse.Failure failure -> new PaymentResult.Failure(failure.errorCode(), failure.errorDescription());
            case PaymentProcessorResponse.Pending pending -> new PaymentResult.Pending(pending.processorRef());
        };
    }
    
    @Override
    public PaymentResult capture(UUID paymentId) {
        return null;
    }
}
