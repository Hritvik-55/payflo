package com.payflo.payflo.payment.processor.strategy;

import com.payflo.payflo.common.util.RandomizerUtil;
import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.processor.PaymentProcessor;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorRequest;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;

public class UpiPaymentProcessor implements PaymentProcessor {
    
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {
        final String VPA_CODE_FAIL = "fail@okhdfc";
        String bankCode = paymentProcessorRequest.methodDetails() != null ? paymentProcessorRequest.methodDetails().get("vpa").toString() : "";
        
        if(bankCode.equals(VPA_CODE_FAIL)) {
            return new PaymentProcessorResponse.Failure("UPI_REJECTED", "Bank rejected the transaction registration.");
        }
        
        String procesorRef = "UPI_PROCESSOR_" + RandomizerUtil.randomBase64String(16);
        
        String bankRef = "BANK_REF" + RandomizerUtil.randomBase64String(16);
        
        return new  PaymentProcessorResponse.Success(procesorRef, bankRef);
    }
    
}

