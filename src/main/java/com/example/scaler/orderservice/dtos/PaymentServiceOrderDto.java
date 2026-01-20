package com.example.scaler.orderservice.dtos;

import com.example.scaler.orderservice.models.enums.PaymentStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentServiceOrderDto {
    
    private Long orderId;
    private PaymentStatus paymentStatus;
}
