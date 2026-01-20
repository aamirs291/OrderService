package com.example.scaler.orderservice.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartSnapshot {
    
    private Long cartId;
    private Long userId;
    public Long totalAmount;

}
