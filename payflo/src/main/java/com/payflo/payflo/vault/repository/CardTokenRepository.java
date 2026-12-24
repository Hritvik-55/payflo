package com.payflo.payflo.vault.repository;

import com.payflo.payflo.vault.entity.CardToken;
import com.payflo.payflo.vault.service.VaultService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CardTokenRepository extends JpaRepository<CardToken, UUID> {
    Optional<CardToken> findByTokenAndRevokedAtIsNull(String token);
}
