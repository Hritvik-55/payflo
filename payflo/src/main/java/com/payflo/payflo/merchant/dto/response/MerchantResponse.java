package com.payflo.payflo.merchant.dto.response;

import com.payflo.payflo.common.enums.BusinessType;
import com.payflo.payflo.common.enums.MerchantStatus;
import lombok.Builder;

import java.util.UUID;

@Builder
public record MerchantResponse(
        UUID id,
        String name,
        String businessName,
        String email,
        String contactNumber,
        String websiteUrl,
        BusinessType businessType,
        MerchantStatus merchantStatus,
        String gstNumber,
        String panNumber
) {
}
