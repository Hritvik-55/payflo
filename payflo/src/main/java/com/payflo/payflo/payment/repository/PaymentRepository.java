package com.payflo.payflo.payment.repository;

import com.payflo.payflo.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    List<Payment> findByOrderRecord_Id(UUID orderId);
    Optional<Payment> findByIdAndMerchantId(UUID paymentId, UUID merchantId);
}
