package com.payflo.payflo.vault.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vault_card")
public class VaultCard {
    
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 4)
    private String lastFour;
    @Column(nullable = false, length = 6)
    private String bin;
    @Column(nullable = false, length = 100)
    private byte[] encryptedPan;
    @Column(nullable = false, length = 100)
    private byte[] encryptedDek;
    @Column(nullable = false, length = 50)
    private String brand;
    @Column(nullable = false, length = 20)
    private String expiryMonth;
    @Column(nullable = false, length = 4)
    private String expiryYear;
    @Column(nullable = false, length = 100)
    private String cardHolderName;
    private LocalDateTime deletedAt;
    
}
