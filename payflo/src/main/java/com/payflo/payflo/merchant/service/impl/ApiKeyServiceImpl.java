package com.payflo.payflo.merchant.service.impl;

import com.payflo.payflo.common.exception.ResourceNotFoundException;
import com.payflo.payflo.common.util.RandomizerUtil;
import com.payflo.payflo.merchant.dto.request.CreateApiKeyRequest;
import com.payflo.payflo.merchant.dto.response.ApiKeyCreatedResponse;
import com.payflo.payflo.merchant.dto.response.ApiKeyResponse;
import com.payflo.payflo.merchant.entity.ApiKey;
import com.payflo.payflo.merchant.entity.Merchant;
import com.payflo.payflo.merchant.repository.ApiKeyRepository;
import com.payflo.payflo.merchant.repository.MerchantRespository;
import com.payflo.payflo.merchant.service.ApiKeyService;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiKeyServiceImpl implements ApiKeyService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final ApiKeyRepository apiKeyRepository;
    private final MerchantRespository merchantRespository;

    @Override
    @Transactional
    public ApiKeyCreatedResponse createApiKey(UUID merchantId, CreateApiKeyRequest apiKeyRequest) {
        Merchant merchant = merchantRespository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant", merchantId));

        String keyId = "pfl_" + apiKeyRequest.getEnvironment().name().toLowerCase() + "_" + RandomizerUtil.randomBase64String(24);
        String keySecret = RandomizerUtil.randomBase64String(48);

        ApiKey apiKey = ApiKey.builder()
                .merchant(merchant)
                .keyId(keyId)
                .keySecretHash(sha256Hex(keySecret)) // TODO : Encode with BCrypt instead of SHA-256 for better security
                .environment(apiKeyRequest.getEnvironment())
                .build();
        apiKey = apiKeyRepository.save(apiKey);

        return new ApiKeyCreatedResponse(
                apiKey.getId(),
                apiKey.getKeyId(),
                keySecret,
                apiKey.getEnvironment().name()
        );
    }
    
    @Override
    public List<ApiKeyResponse> getApiKeys(UUID merchantId) {
        return apiKeyRepository.findByMerchant_Id(merchantId).stream()
                .map(apiKey -> new ApiKeyResponse(
                        apiKey.getId(),
                        apiKey.getKeyId(),
                        apiKey.getEnvironment(),
                        apiKey.isEnabled(),
                        null,
                        apiKey.getLastUsedAt()
                        
                ))
                .toList();
    }
    
    @Override
    @Transactional
    public void revoke(UUID merchantId, UUID apiKeyId) {
        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .filter(key -> key.getMerchant().getId().equals(merchantId))
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", apiKeyId));
        apiKey.setEnabled(false);
    }
    
    @Override
    @Transactional
    public @Nullable ApiKeyCreatedResponse rotateApiKey(UUID merchantId, UUID apiKeyId) {
        ApiKey apiKey = apiKeyRepository.findById(apiKeyId)
                .filter(key -> key.getMerchant().getId().equals(merchantId))
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", apiKeyId));

        String newRawSecret = RandomizerUtil.randomBase64String(48); // TODO : Encode with BCrypt instead of SHA-256 for better security
        apiKey.setPreviousKeySecretHash(apiKey.getKeySecretHash());
        apiKey.setKeySecretHash(sha256Hex(newRawSecret));
        apiKey.setRotatedAt(java.time.LocalDateTime.now());
        apiKey.setGracePeriodEndsAt(LocalDateTime.now().plusHours(24)); // Set grace period for 24 hours
        apiKey = apiKeyRepository.save(apiKey);
        
        return new ApiKeyCreatedResponse(
                apiKey.getId(),
                apiKey.getKeyId(),
                newRawSecret,
                apiKey.getEnvironment().name()
        );
    }
    
    private static String randomToken(int byteLength) {
        byte[] bytes = new byte[byteLength];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256Hex(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
