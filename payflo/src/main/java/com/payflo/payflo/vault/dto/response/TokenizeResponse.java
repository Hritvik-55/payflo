package com.payflo.payflo.vault.dto.response;

import com.payflo.payflo.common.enums.CardBrand;

public record TokenizeResponse(
        String token,
        String lastFour,
        CardBrand brand,
        Integer expiryMonth,
        Integer expiryYear
        
) {
}
