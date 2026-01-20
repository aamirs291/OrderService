package com.example.scaler.orderservice.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.scaler.orderservice.dtos.PaymentServiceRequestDto;
import com.example.scaler.orderservice.dtos.PaymentServiceResponseDto;

@FeignClient(name = "paymentService", url = "${paymentservice.url}")
public interface PaymentClient {

    @PostMapping("/payments/initiate" )
    public PaymentServiceResponseDto generatePaymentLink(@RequestBody PaymentServiceRequestDto paymentServiceRequestDto);
    
} 
