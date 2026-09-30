package com.payflo.payflo.merchant.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "customer",
        indexes = {
                @Index(name = "idx_customer_merchant_id", columnList = "merchant_id"),
                @Index(name = "idx_customer_email", columnList = "email"),
        })
public class Customer extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(nullable = false)
    private String email;
    @Column(length = 13)
    private String contactNumber;
    private LocalDateTime deletedAt;
}
