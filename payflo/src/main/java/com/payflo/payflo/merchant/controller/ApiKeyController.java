package com.payflo.payflo.merchant.controller;

import com.payflo.payflo.merchant.dto.request.CreateApiKeyRequest;
import com.payflo.payflo.merchant.dto.response.ApiKeyCreatedResponse;
import com.payflo.payflo.merchant.dto.response.ApiKeyResponse;
import com.payflo.payflo.merchant.service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/merchants/{merchantId}/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {
    
    private final ApiKeyService apiKeyService;
    
    @PostMapping
    public ResponseEntity<ApiKeyCreatedResponse> createApiKey(@PathVariable UUID merchantId,
                                                              @Valid @RequestBody CreateApiKeyRequest apiKeyRequest) {
        return ResponseEntity.status(201).body(apiKeyService.createApiKey(merchantId, apiKeyRequest));
    }
    
    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> getApiKeys(@PathVariable UUID merchantId) {
        // Implementation for retrieving API keys
        return ResponseEntity.ok(apiKeyService.getApiKeys(merchantId));
    }
    
    @DeleteMapping("/{apiKeyId}")
    public ResponseEntity<Void> deleteApiKey(@PathVariable UUID merchantId, @PathVariable UUID apiKeyId) {
        // Implementation for deleting an API key
        apiKeyService.revoke(merchantId, apiKeyId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{apiKeyId}/rotate")
    public ResponseEntity<ApiKeyCreatedResponse> rotateApiKey(@PathVariable UUID merchantId, @PathVariable UUID apiKeyId) {
        // Implementation for rotating an API key
        ApiKeyCreatedResponse newApiKey = apiKeyService.rotateApiKey(merchantId, apiKeyId);
        return ResponseEntity.ok(newApiKey);
    }
}
