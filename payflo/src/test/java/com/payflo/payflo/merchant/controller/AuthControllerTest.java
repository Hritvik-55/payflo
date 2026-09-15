package com.payflo.payflo.merchant.controller;

import com.payflo.payflo.common.exception.DuplicateResourceException;
import com.payflo.payflo.merchant.dto.request.MerchantSignUpRequest;
import com.payflo.payflo.merchant.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    void signup_returns409_whenEmailAlreadyExists() throws Exception {
        when(authService.signup(any())).thenThrow(
                new DuplicateResourceException("MERCHANT_ALREADY_EXISTS", "Merchant with email a@b.com already exists"));

        MerchantSignUpRequest request = MerchantSignUpRequest.builder()
                .name("Test")
                .businessName("Test Biz")
                .email("a@b.com")
                .password("password123")
                .contactNumber("9876543210")
                .businessType(com.payflo.payflo.common.enums.BusinessType.values()[0])
                .build();

        mockMvc.perform(post("/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("MERCHANT_ALREADY_EXISTS"));
    }
}
