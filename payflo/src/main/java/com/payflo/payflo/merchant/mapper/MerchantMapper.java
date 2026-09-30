package com.payflo.payflo.merchant.mapper;

import com.payflo.payflo.merchant.dto.request.MerchantSignUpRequest;
import com.payflo.payflo.merchant.dto.response.MerchantResponse;
import com.payflo.payflo.merchant.entity.Merchant;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MerchantMapper {
    
    Merchant toEntityFromSignupRequest(MerchantSignUpRequest request);
    
    MerchantResponse toResponse(Merchant merchant);
}
