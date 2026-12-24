package com.payflo.payflo.payment.statemachine;

import com.payflo.payflo.common.enums.PaymentEvent;
import com.payflo.payflo.common.enums.PaymentStatus;
import com.payflo.payflo.payment.entity.Payment;
import com.payflo.payflo.payment.entity.PaymentTransitionLog;
import com.payflo.payflo.payment.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {
    
    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;
    
    public PaymentStatus apply(Payment payment, PaymentEvent paymentEvent) {

        PaymentStatus previous = payment.getStatus();
        PaymentStatus next = paymentStateMachine.transition(previous, paymentEvent);
        payment.setStatus(next);
        PaymentTransitionLog log = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(previous)
                .event(paymentEvent)
                .toStatus(next)
                .actor("SYSTEM") // TODO: fetch merchant context to identify
                .occuredAt(LocalDateTime.now())
                .build();
        paymentTransitionLogRepository.save(log);
        return next;
        
    }
}
