package com.payflo.payflo.merchant.service;

import com.payflo.payflo.merchant.dto.request.CreateApiKeyRequest;
import com.payflo.payflo.merchant.dto.response.ApiKeyCreatedResponse;
import com.payflo.payflo.merchant.dto.response.ApiKeyResponse;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

public interface ApiKeyService {
    ApiKeyCreatedResponse createApiKey(UUID merchantId, CreateApiKeyRequest apiKeyRequest);
    
    List<ApiKeyResponse> getApiKeys(UUID merchantId);
    
    void revoke(UUID merchantId, UUID apiKeyId);
    
    ApiKeyCreatedResponse rotateApiKey(UUID merchantId, UUID apiKeyId);
}
