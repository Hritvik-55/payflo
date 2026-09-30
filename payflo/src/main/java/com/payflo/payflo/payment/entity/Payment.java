package com.payflo.payflo.payment.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import com.payflo.payflo.common.entity.Money;
import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.common.enums.PaymentStatus;
import com.payflo.payflo.merchant.entity.Merchant;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "payment", indexes = {
        @Index(name = "idx_payment_order_id", columnList = "order_id"),
        @Index(name = "idx_payment_merchant_id", columnList = "merchant_id"),
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Payment extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderRecord orderRecord;
    @Column(name = "merchant_id", nullable = false)
    private UUID merchantId;
    @Column(nullable = false, length = 100)
    private String idempotencyKey;
    
    private Money amount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> methodDetails;
    @Column(length = 100)
    private String bankReference;
    @Column(length = 100)
    private String processorReference;
    @Column(length = 100)
    private String errorCode;
    @Column(length = 500)
    private String errorMessage;
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amountUnits", column = @Column(name = "refund_amount_units", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "refund_amount_currency", nullable = false))
    })
    
    private Money refundedAmount;
    private LocalDateTime capturedAt;
    private LocalDateTime settledAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    
}
