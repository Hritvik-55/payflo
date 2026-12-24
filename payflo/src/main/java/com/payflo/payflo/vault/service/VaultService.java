package com.payflo.payflo.vault.service;

import com.payflo.payflo.common.entity.Money;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;
import com.payflo.payflo.vault.dto.request.TokenizeRequest;
import com.payflo.payflo.vault.dto.response.TokenizeResponse;

import java.util.Map;
import java.util.UUID;

public interface VaultService {
    TokenizeResponse tokenize(TokenizeRequest tokenizeRequest, UUID merchantId);
    
    PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails);
}
