package com.example.scaler.orderservice.services.adapters;

import org.springframework.stereotype.Component;

import com.example.scaler.orderservice.dtos.CartServiceApiResponseDto;
import com.example.scaler.orderservice.dtos.CartSnapshot;

@Component
public class CartToOrderAdapter {

    public CartSnapshot convertToCartSnapshot(CartServiceApiResponseDto cartServiceApiResponseDto){

        CartSnapshot cartSnapshot = new CartSnapshot();
        cartSnapshot.setCartId(cartServiceApiResponseDto.getCartId());
        cartSnapshot.setUserId(cartServiceApiResponseDto.getUserId());
        cartSnapshot.setTotalAmount(cartServiceApiResponseDto.getTotalAmount());
        
        return cartSnapshot;
    }
   
}