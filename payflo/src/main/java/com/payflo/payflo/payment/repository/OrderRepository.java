package com.payflo.payflo.payment.repository;

import com.payflo.payflo.payment.entity.OrderRecord;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.nio.channels.FileChannel;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderRecord, UUID> {
    boolean existsByMerchantIdAndReceipt(UUID merchantId, @Size(max = 100, message = "Receipt must be at most 100 characters") String receipt);
    
    Optional<OrderRecord> findByIdAndMerchantId(UUID orderId, UUID merchantId);
}
