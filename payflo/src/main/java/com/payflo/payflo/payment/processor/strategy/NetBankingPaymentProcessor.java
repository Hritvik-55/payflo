package com.payflo.payflo.payment.processor.strategy;

import com.payflo.payflo.common.util.RandomizerUtil;
import com.payflo.payflo.payment.processor.PaymentProcessor;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorRequest;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;

public class NetBankingPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {
        final String BANK_CODE_FAIL = "BANK_CODE_FAIL";
        String bankCode = paymentProcessorRequest.methodDetails() != null ? paymentProcessorRequest.methodDetails().get("BANK").toString() : "";
        
        if(bankCode.equals(BANK_CODE_FAIL)) {
            return new PaymentProcessorResponse.Failure("BANK_REJECTED", "Bank rejected the transaction registration.");
        }
        
        String procesorRef = "NBK_PROCESSOR_" + RandomizerUtil.randomBase64String(16);
        
        String redirectRef = "https://REDIRECT_BANK.com/" + procesorRef;
        
        return new  PaymentProcessorResponse.Success(procesorRef, redirectRef);
    }
}
