package com.payflo.payflo.payment.config;

import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.payment.processor.PaymentProcessor;
import com.payflo.payflo.payment.processor.strategy.NetBankingPaymentProcessor;
import com.payflo.payflo.payment.processor.strategy.CardPaymentProcessor;
import com.payflo.payflo.payment.processor.strategy.UpiPaymentProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentProcessorConfig {
    
    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessorRequestMap() {
        return Map.of(
                PaymentMethod.CARD, new CardPaymentProcessor(),
                PaymentMethod.NETBANKING, new NetBankingPaymentProcessor(),
                PaymentMethod.UPI, new UpiPaymentProcessor()
        );
    }
}
