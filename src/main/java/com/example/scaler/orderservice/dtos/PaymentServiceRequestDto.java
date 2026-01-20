package com.example.scaler.orderservice.dtos;

import com.example.scaler.orderservice.models.Order;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentServiceRequestDto {

    private Long orderId;
    private Long totalAmount;
    private String currency;

    public PaymentServiceRequestDto(Long orderId, Long totalAmount, String currency){
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.currency = currency;
    }

    public static PaymentServiceRequestDto fromOrder(Order order){
        
        return new PaymentServiceRequestDto(order.getId(), order.getTotalAmount(), "INR");
    }
    
}
