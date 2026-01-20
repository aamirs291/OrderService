package com.example.scaler.orderservice.clients;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.scaler.orderservice.dtos.CartServiceApiResponseDto;

@FeignClient(name = "cartService", url = "${cartservice.url}")
public interface CartClient {

    @GetMapping("/cart")
    public CartServiceApiResponseDto getActiveCart();

    @PostMapping("/cart")
    public CartServiceApiResponseDto updateActiveCartStatus();

}
