package com.payflo.payflo.vault.entity;

import com.payflo.payflo.common.enums.CardBrand;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vault_card")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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
    private CardBrand brand;
    @Column(nullable = false, length = 20)
    private String expiryMonth;
    @Column(nullable = false, length = 4)
    private String expiryYear;
    @Column(nullable = false, length = 100)
    private String cardHolderName;
    private LocalDateTime deletedAt;
    
}
