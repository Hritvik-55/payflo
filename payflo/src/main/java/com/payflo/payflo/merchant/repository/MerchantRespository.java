package com.payflo.payflo.merchant.repository;

import com.payflo.payflo.merchant.entity.Merchant;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
public interface MerchantRespository extends JpaRepository<Merchant, UUID> {
    boolean existsByEmail(@Email @NotNull(message = "Email is required") String email);
}
