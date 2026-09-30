package com.payflo.payflo.payment.mapper;

import com.payflo.payflo.payment.dto.response.OrderResponse;
import com.payflo.payflo.payment.entity.OrderRecord;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    OrderResponse toResponse(OrderRecord order);
}
