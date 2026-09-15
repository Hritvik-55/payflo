package com.payflo.payflo.merchant.dto.response;

import com.payflo.payflo.common.enums.Environment;

import java.time.LocalDateTime;
import java.util.UUID;

public record ApiKeyResponse(
    UUID id,
    String keyId,
    Environment environment,
    boolean enabled,
    LocalDateTime createdAt,
    LocalDateTime lastUsedAt
) {
}
