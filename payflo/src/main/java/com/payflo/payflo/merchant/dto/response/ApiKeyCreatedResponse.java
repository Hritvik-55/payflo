package com.payflo.payflo.merchant.dto.response;

import java.util.UUID;

public record ApiKeyCreatedResponse(
        UUID id,
        String keyId,
        String keySecret,
        String environment
) {
}
