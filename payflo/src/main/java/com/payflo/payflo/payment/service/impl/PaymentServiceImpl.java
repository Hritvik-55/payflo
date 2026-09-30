package com.payflo.payflo.payment.service.impl;

import com.payflo.payflo.common.enums.OrderStatus;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    private final OrderRepository orderRepository;
    private  final PaymentRepository paymentRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    
    @Override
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
                payment.setStatus(PaymentStatus.FAILED);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorMessage(failure.errorDescription());
            }
            
        }
        payment = paymentRepository.save(payment);
        orderRepository.save(orderRecord);
        
        return paymentMapper.toResponse(payment);
    }
}
