package com.payflo.payflo.vault.controller;

import com.payflo.payflo.vault.dto.request.TokenizeRequest;
import com.payflo.payflo.vault.dto.response.TokenizeResponse;
import com.payflo.payflo.vault.service.VaultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/vault")
public class VaultController {
    private final VaultService vaultService;
    UUID merchantId = UUID.fromString("3c516a4c-844f-4def-8b68-fc9454be4974"); // ponytail: hardcoded until merchant auth context is wired in, replace with authenticated merchant lookup
    
    @PostMapping("/tokenize")
    public ResponseEntity<TokenizeResponse> tokenize(@Valid @RequestBody TokenizeRequest tokenizeRequest) {
        // Implementation for tokenizing card details
        return ResponseEntity.status(HttpStatus.CREATED).body(vaultService.tokenize(tokenizeRequest, merchantId));
    }
}
