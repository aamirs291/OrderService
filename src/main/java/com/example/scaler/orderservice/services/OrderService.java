package com.example.scaler.orderservice.services;

import java.util.List;

import com.example.scaler.orderservice.dtos.PaymentServiceOrderDto;
import com.example.scaler.orderservice.exceptions.NoActiveCartFoundException;
import com.example.scaler.orderservice.models.Order;

public interface OrderService {

    Order checkout(Long userId) throws NoActiveCartFoundException;

    Order getOrderById(Long orderId);

    List<Order> getOrdersByUser(Long userId);

    Order updateOrderStatus(PaymentServiceOrderDto paymentServiceOrderDto);

    // Order retryPayment(Long orderId);
}

