package com.payflo.payflo.payment.config;

import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.adapter.CardPaymentAdapter;
import com.payflo.payflo.payment.gateway.adapter.NetBankingAdapter;
import com.payflo.payflo.payment.gateway.adapter.UpiPaymentAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentAdapterConfig {
    
    @Bean
    public Map<PaymentMethod, PaymentAdapter> paymentAdapters() {
        return Map.of(
            PaymentMethod.CARD, new CardPaymentAdapter(),
            PaymentMethod.NETBANKING, new NetBankingAdapter(),
            PaymentMethod.UPI, new UpiPaymentAdapter()
        );
    }
}
