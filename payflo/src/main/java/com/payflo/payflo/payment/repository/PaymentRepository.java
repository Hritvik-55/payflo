package com.payflo.payflo.payment.repository;

import com.payflo.payflo.common.enums.PaymentStatus;
import com.payflo.payflo.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findByOrderRecord_Id(UUID orderId);
    Optional<Payment> findByIdAndMerchantId(UUID paymentId, UUID merchantId);
    
    List<Payment> findByStatusAndCreatedAtBefore(PaymentStatus paymentStatus, LocalDateTime globalWindow);
}
