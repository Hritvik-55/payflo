package com.payflo.payflo.operations.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public class SettlementPaymentId{
    private UUID settlementId;
    private UUID paymentId;
}
