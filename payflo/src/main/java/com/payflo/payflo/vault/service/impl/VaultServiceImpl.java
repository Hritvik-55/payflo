package com.payflo.payflo.vault.service.impl;

import com.payflo.payflo.common.entity.Money;
import com.payflo.payflo.common.enums.CardBrand;
import com.payflo.payflo.common.exception.ResourceNotFoundException;
import com.payflo.payflo.common.util.RandomizerUtil;
import com.payflo.payflo.payment.processor.PaymentProcessor;
import com.payflo.payflo.payment.processor.PaymentProcessorRouter;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorRequest;
import com.payflo.payflo.payment.processor.dto.PaymentProcessorResponse;
import com.payflo.payflo.vault.config.VaultEncryptionConfig;
import com.payflo.payflo.vault.dto.request.TokenizeRequest;
import com.payflo.payflo.vault.dto.response.TokenizeResponse;
import com.payflo.payflo.vault.entity.CardToken;
import com.payflo.payflo.vault.entity.VaultCard;
import com.payflo.payflo.vault.repository.CardTokenRepository;
import com.payflo.payflo.vault.repository.VaultCardRepository;
import com.payflo.payflo.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VaultServiceImpl implements VaultService {
    
    private final VaultCardRepository vaultCardRepository;
    private final CardTokenRepository cardTokenRepository;
    private  final BytesEncryptor dekEncryptor;
    private final PaymentProcessorRouter paymentProcessorRouter;
    
    @Override
    @Transactional
    public TokenizeResponse tokenize(TokenizeRequest tokenizeRequest, UUID merchantId) {
        
        String lastFour = tokenizeRequest.pan().substring(tokenizeRequest.pan().length() - 4);
        String bin = tokenizeRequest.pan().substring(0, 6);
        CardBrand cardBrand = detectBrand(tokenizeRequest.pan());
        
        byte[] dek = KeyGenerators.secureRandom(32).generateKey();
        byte[] encryptedPan = VaultEncryptionConfig.panEncryptor(dek)
                .encrypt(tokenizeRequest.pan().getBytes(StandardCharsets.UTF_8));
        
        byte[] enxryptedDek = dekEncryptor.encrypt(dek);
        
        VaultCard vaultCard = vaultCardRepository.save(VaultCard.builder()
                .bin(bin)
                .lastFour(lastFour)
                .brand(cardBrand)
                .encryptedPan(encryptedPan)
                .encryptedDek(enxryptedDek)
                .expiryMonth(tokenizeRequest.expireMonth().toString())
                .expiryYear(tokenizeRequest.expireYear().toString())
                .cardHolderName(tokenizeRequest.cardHolderName())
                .build());
        
        String token = "tok_" + RandomizerUtil.randomBase64String(32);
        
        cardTokenRepository.save(CardToken.builder()
                        .token(token)
                        .vaultCard(vaultCard)
                        .customer(tokenizeRequest.customerId())
                        .merchant(merchantId)
                
                .build());
        
        return new TokenizeResponse(token, lastFour, cardBrand, tokenizeRequest.expireMonth(),  tokenizeRequest.expireYear());
    }
    
    @Override
    public PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails) {
        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtIsNull(token)
                .orElseThrow(() -> new ResourceNotFoundException("CardToken", token));
        
        VaultCard vaultCard = cardToken.getVaultCard();
        byte[] panBytes = null;
        try {
            byte[] dek = dekEncryptor.decrypt(vaultCard.getEncryptedDek());
            panBytes = VaultEncryptionConfig.panEncryptor(dek).decrypt(vaultCard.getEncryptedPan());
            
            String pan = new String(panBytes, StandardCharsets.UTF_8);
            String expiry = vaultCard.getExpiryMonth() + "/" + vaultCard.getExpiryYear();
            
            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest
                    .cardPaymentRequest(paymentId, pan, expiry, amount, methodDetails);
            log.info("Vault charge registered, token: {}****", token.substring(0,4));
            return paymentProcessorRouter.charge(paymentProcessorRequest);
        }
        catch (Exception e) {
            log.warn("Vault charge failed, token = {}****",  token.substring(0,4));
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED",e.getMessage());
        } finally {
            if(panBytes != null) {
                Arrays.fill(panBytes, (byte) 0);
            }
        }
        
    }
    
    private CardBrand detectBrand( String pan) {
        if(pan.startsWith("4") ) return CardBrand.VISA;
        if(pan.startsWith("5") || pan.startsWith("2") ) return CardBrand.MASTERCARD;
        if (pan.startsWith("37") || pan.startsWith("34")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }
}
