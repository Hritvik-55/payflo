package com.payflo.payflo.payment.config;

import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.payment.gateway.PaymentAdapter;
import com.payflo.payflo.payment.gateway.adapter.CardPaymentAdapter;
import com.payflo.payflo.payment.gateway.adapter.NetBankingAdapter;
import com.payflo.payflo.payment.gateway.adapter.UpiPaymentAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class PaymentAdapterConfig {
    
    private final NetBankingAdapter netBankingAdapter;
    private final  UpiPaymentAdapter upiPaymentAdapter;
    private final CardPaymentAdapter cardPaymentAdapter;
    
    @Bean
    public Map<PaymentMethod, PaymentAdapter> paymentAdapters() {
        return Map.of(
            PaymentMethod.CARD, cardPaymentAdapter,
            PaymentMethod.NETBANKING, netBankingAdapter,
            PaymentMethod.UPI, upiPaymentAdapter
        );
    }
}
