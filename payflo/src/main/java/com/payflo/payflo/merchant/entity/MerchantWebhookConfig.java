package com.payflo.payflo.merchant.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "merchant_webhook_config", indexes = {
        @Index(name = "idx_merchant_webhook_config_merchant_id", columnList = "merchant_id, enabled")
})
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MerchantWebhookConfig extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    @Column(nullable = false, length = 500)
    private String targetUrl;
    @Column(length = 500)
    private String webhookSecretHash;
    @Column(nullable = false)
    private Boolean enabled = true;
    @Column(length = 500)
    private String eventTypes;
    
    
}
