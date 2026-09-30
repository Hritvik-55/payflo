package com.payflo.payflo.payment.entity;

import com.payflo.payflo.common.entity.BaseEntity;
import com.payflo.payflo.common.enums.PaymentEvent;
import com.payflo.payflo.common.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_transition_log", indexes = {
        @Index(name = "idx_payment_transition_log_payment_id", columnList = "payment_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentTransitionLog extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;
    @Enumerated(EnumType.STRING)
    @Column(length = 30, name = "from_status")
    private PaymentStatus fromStatus;
    @Enumerated(EnumType.STRING)
    @Column(length = 30, name = "event", nullable = false)
    private PaymentEvent event;
    @Enumerated(EnumType.STRING)
    @Column(length = 30, name = "to_status", nullable = false)
    private PaymentStatus toStatus;
    @Column(name = "actor", length = 100)
    private String actor;
    @Column(name = "occured_at", nullable = false)
    private LocalDateTime occuredAt;
  
}
