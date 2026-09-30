package com.payflo.payflo.merchant.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import com.payflo.payflo.common.enums.Environment;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "api_key",
        indexes = {
                @Index(name = "idx_api_key_merchant_env", columnList = "merchant_id, environment, enabled"),
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiKey extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    @Column(nullable = false, length = 50, unique = true)
    private String keyId;
    @Column(length = 200)
    private String previousKeySecretHash;
    @Column(nullable = false, length = 200)
    private String keySecretHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Environment environment; // "sandbox" or "production"
    @Builder.Default
    @Column(nullable = false)
    private boolean enabled = true;
    private LocalDateTime lastUsedAt;
    private LocalDateTime rotatedAt;
    private LocalDateTime gracePeriodEndsAt;
}
