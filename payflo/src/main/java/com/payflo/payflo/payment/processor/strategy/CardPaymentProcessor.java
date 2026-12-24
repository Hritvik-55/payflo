package com.payflo.payflo.payment.processor.strategy;

import com.payflo.payflo.common.util.RandomizerUtil;
import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.processor.PaymentProcessor;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorRequest;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CardPaymentProcessor implements PaymentProcessor {
    
    public static final String PAN_CARD_DECLINED = "400000000002";
    public static final String PAN_CARD_EXPIRED = "400000000069";
    
    @Override
    public PaymentProcessorResponse charge(PaymentProcessorRequest paymentProcessorRequest) {
        String pan = paymentProcessorRequest.pan();
        if(pan.equals(PAN_CARD_DECLINED)) {
            log.warn("CARD_DECLINE");
            return new PaymentProcessorResponse.Failure("CARD_DECLINED", "Card declined the transaction registration.");
        }
        if(pan.equals(PAN_CARD_EXPIRED)) {
            log.warn("CARD_EXPIRED");
            return new PaymentProcessorResponse.Failure("CARD_EXPIRED", "Card expired the transaction registration.");
        }
        String procesorRef = "CARD_PROCESSOR_" + RandomizerUtil.randomBase64String(16);
        
        return new PaymentProcessorResponse.Pending(procesorRef);
        
    }
}
