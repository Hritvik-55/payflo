package com.payflo.payflo.payment.service.impl;

import com.payflo.payflo.common.enums.OrderStatus;
import com.payflo.payflo.common.enums.PaymentEvent;
import com.payflo.payflo.common.enums.PaymentMethod;
import com.payflo.payflo.common.enums.PaymentStatus;
import com.payflo.payflo.common.exception.BusinessRuleViolationException;
import com.payflo.payflo.common.exception.ResourceNotFoundException;
import com.payflo.payflo.payment.dto.request.PaymentInitRequest;
import com.payflo.payflo.payment.dto.response.PaymentResponse;
import com.payflo.payflo.payment.entity.OrderRecord;
import com.payflo.payflo.payment.entity.Payment;
import com.payflo.payflo.payment.gateway.PaymentGatewayRouter;
import com.payflo.payflo.payment.gateway.dto.PaymentRequest;
import com.payflo.payflo.payment.gateway.dto.PaymentResult;
import com.payflo.payflo.payment.mapper.PaymentMapper;
import com.payflo.payflo.payment.repository.OrderRepository;
import com.payflo.payflo.payment.repository.PaymentRepository;
import com.payflo.payflo.payment.service.PaymentService;
import com.payflo.payflo.payment.statemachine.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    private final OrderRepository orderRepository;
    private  final PaymentRepository paymentRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;
    
    @Override
    @Transactional()
    public PaymentResponse initiatePayment(UUID merchantId, PaymentInitRequest request) {
        OrderRecord orderRecord = orderRepository.findByIdAndMerchantId(request.orderId(), merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", request.orderId()));
        if(orderRecord.getOrderStatus() != OrderStatus.CREATED && orderRecord.getOrderStatus() != OrderStatus.ATTEMPTED) {
            throw new BusinessRuleViolationException("ORDER_NOT_PAYABLE", "Order is not in a payable state. Current status: " + orderRecord.getOrderStatus());
        }
        orderRecord.setOrderStatus(OrderStatus.ATTEMPTED);
        orderRecord.setAttempts(orderRecord.getAttempts() + 1);
        
        Payment payment = Payment.builder()
                .orderRecord(orderRecord)
                .merchantId(merchantId)
                .amount(orderRecord.getAmount())
                .status(PaymentStatus.CREATED)
                .paymentMethod(request.paymentMethod())
                .methodDetails(request.methodDetails())
                .build();
        payment = paymentRepository.save(payment);
        PaymentRequest paymentRequest = new PaymentRequest(payment.getId(),
                request.orderId() ,
                merchantId,
                orderRecord.getAmount(),
                request.paymentMethod(),
                request.methodDetails());
        PaymentResult result = paymentGatewayRouter.initiate(paymentRequest);
        
        switch (result) {
            case PaymentResult.Pending(String registrationReference) ->
                    payment.setProcessorReference(registrationReference);
            case PaymentResult.Failure failure -> {
//                payment.setStatus(PaymentStatus.FAILED);
                paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAILURE);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorMessage(failure.errorDescription());
            }
            
            case PaymentResult.Success success -> {
            
            }
        }
        payment = paymentRepository.save(payment);
        orderRepository.save(orderRecord);
        
        return paymentMapper.toResponse(payment);
    }
    
    @Override
    public PaymentResponse capturePayment(UUID merchantId, UUID paymentId) {
        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId, merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));
        // Implementation for capturing payment
//         payment.setStatus(PaymentStatus.CAPTURING); // TODO statemachine
        paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getPaymentMethod(), paymentId);
        
        if(paymentResult instanceof PaymentResult.Success success) {
//            payment.setStatus(PaymentStatus.CAPTURED);
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setCapturedAt(LocalDateTime.now());
            log.info("Payment captured successfully for payment ID: {}", paymentId);
        }
        else if (paymentResult instanceof PaymentResult.Failure  failure) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAILURE);
            payment.setErrorCode(failure.errorCode());
            payment.setErrorMessage(failure.errorDescription());
            log.warn("Payment capture failed for payment ID: {}", paymentId);
        }
        payment = paymentRepository.save(payment);
        return paymentMapper.toResponse(payment);
    }
}
