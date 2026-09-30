package com.payflo.payflo.merchant.mapper;

import com.payflo.payflo.merchant.dto.response.ApiKeyCreatedResponse;
import com.payflo.payflo.merchant.dto.response.ApiKeyResponse;
import com.payflo.payflo.merchant.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApiKeyMapper {
    
    ApiKeyCreatedResponse toCreatedResponse(ApiKey apiKey);
    
    List<ApiKeyResponse> toResponseList(List<ApiKey> apiKeys);
}
