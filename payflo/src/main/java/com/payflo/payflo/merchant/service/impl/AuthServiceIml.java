package com.payflo.payflo.merchant.service.impl;

import com.payflo.payflo.common.enums.MerchantStatus;
import com.payflo.payflo.common.enums.UserRole;
import com.payflo.payflo.common.exception.DuplicateResourceException;
import com.payflo.payflo.merchant.dto.request.MerchantSignUpRequest;
import com.payflo.payflo.merchant.dto.response.MerchantResponse;
import com.payflo.payflo.merchant.entity.AppUser;
import com.payflo.payflo.merchant.entity.Merchant;
import com.payflo.payflo.merchant.mapper.MerchantMapper;
import com.payflo.payflo.merchant.repository.AppUserRepository;
import com.payflo.payflo.merchant.repository.MerchantRespository;
import com.payflo.payflo.merchant.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceIml implements AuthService {
    
    private final AppUserRepository appUserRepository;
    private final MerchantRespository merchantRespository;
    private final MerchantMapper merchantMapper;
    @Override
    @Transactional
    public MerchantResponse signup(MerchantSignUpRequest request) {
        if(merchantRespository.existsByEmail(request.getEmail())){
            log.error("Merchant with email {} already exists", request.getEmail());
            throw new DuplicateResourceException("MERCHANT_ALREADY_EXISTS", "Merchant with email " + request.getEmail() + " already exists");
        }
        Merchant merchant = merchantMapper.toEntityFromSignupRequest(request);
        merchant.setMerchantStatus(MerchantStatus.PENDING_KYC);
        merchant = merchantRespository.save(merchant);
        AppUser appUser = AppUser.builder()
                .email(request.getEmail())
                .passwordHash(request.getPassword()) // TODO : Hash the password before saving
                .role(UserRole.OWNER)
                .merchant(merchant)
                .build();
        appUserRepository.save(appUser);
        
        
        return merchantMapper.toResponse(merchant);
    }
}
