package com.payflo.payflo.payment.mapper;

import com.payflo.payflo.payment.dto.response.PaymentResponse;
import com.payflo.payflo.payment.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    @Mapping(target = "orderId", source = "orderRecord.id")
    @Mapping(target = "paymentStatus", source = "status")
    @Mapping(target = "errorDescription", source = "errorMessage")
    @Mapping(target = "methodDetails", source = "methodDetails")
    PaymentResponse toResponse(Payment payment);
    
    List<PaymentResponse> toResponseList(List<Payment> payments);
}
