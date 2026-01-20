package com.example.scaler.orderservice.dtos;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartServiceApiResponseDto {
    
    private List<Long> productList;
    private Long cartId;
    private Long userId;
    private String cartState;
    public Long totalAmount;

}
