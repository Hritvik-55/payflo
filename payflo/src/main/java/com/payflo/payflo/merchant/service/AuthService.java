package com.payflo.payflo.merchant.service;

import com.payflo.payflo.merchant.dto.request.MerchantSignUpRequest;
import com.payflo.payflo.merchant.dto.response.MerchantResponse;

public interface AuthService {
    MerchantResponse signup(MerchantSignUpRequest request);
}
