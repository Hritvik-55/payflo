package com.payflo.payflo.merchant.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import com.payflo.payflo.common.enums.BusinessType;
import com.payflo.payflo.common.enums.MerchantStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "merchant", indexes = {
        @Index(name = "idx_merchant_status", columnList = "merchantStatus")
})
public class Merchant extends BaseEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 200)
    private String name;
    private String businessName;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(length = 13)
    private String contactNumber;
    private String websiteUrl;
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private BusinessType businessType;
    @Column(length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    private MerchantStatus merchantStatus;
    @Column(length = 200, nullable = false)
    private String gstNumber;
    @Column(length = 10, nullable = false)
    private String panNumber;
    @Column(length = 200, nullable = false)
    private String settlementBankAccountNumber;
    @Column(length = 11, nullable = false)
    private String settlementBankIfscCode;
    @Column(length = 200, nullable = false)
    private String settlementBankAccountHolderName;
}
