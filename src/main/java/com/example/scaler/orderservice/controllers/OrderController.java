package com.example.scaler.orderservice.controllers;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.atn.SemanticContext.OR;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.scaler.orderservice.dtos.OrderDto;
import com.example.scaler.orderservice.dtos.PaymentServiceOrderDto;
import com.example.scaler.orderservice.exceptions.NoActiveCartFoundException;
import com.example.scaler.orderservice.models.Order;
import com.example.scaler.orderservice.services.OrderService;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<OrderDto>> getUserOrders(@AuthenticationPrincipal Jwt jwt) {

        Long userId = jwt.getClaim("userId");

        List<Order> orderList = orderService.getOrdersByUser(userId);

        List<OrderDto> orderDtos = new ArrayList<>();

        for(Order order: orderList){
            orderDtos.add(OrderDto.convertToOrderDto(order));
        }

        return ResponseEntity.ok(orderDtos);
    }

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@AuthenticationPrincipal Jwt jwt) throws NoActiveCartFoundException {

        Long userId = jwt.getClaim("userId");

        try {
            Order order = orderService.checkout(userId);
            OrderDto orderDto = OrderDto.convertToOrderDto(order);
            return ResponseEntity.ok(orderDto);
        } catch (NoActiveCartFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping(params="orderId")
    public ResponseEntity<OrderDto> getOrder(@RequestParam Long orderId) {

        OrderDto orderDto = OrderDto.convertToOrderDto(orderService.getOrderById(orderId));

        return ResponseEntity.ok(orderDto);
    }

    @PostMapping(value="/update")
    public ResponseEntity<OrderDto> updateOrderStatus(@RequestBody PaymentServiceOrderDto paymentServiceOrderDto) {
        
        OrderDto orderdto = OrderDto.convertToOrderDto(orderService.updateOrderStatus(paymentServiceOrderDto));

        return ResponseEntity.ok(orderdto);
        
    }
    

    // @PostMapping("/{orderId}/retry-payment")
    // public ResponseEntity<Order> retryPayment(
    //         @PathVariable Long orderId) {

    //     return ResponseEntity.ok(
    //             orderService.retryPayment(orderId)
    //     );
    // }
}

