package com.example.scaler.orderservice.dtos;

import com.example.scaler.orderservice.models.Order;
import com.example.scaler.orderservice.models.enums.OrderStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderDto {

    private Long orderId;
    private Long userId;
    private Long cartId;
    private Long totalAmount;
    private OrderStatus orderStatus;
    private String paymentLink;

    public static OrderDto convertToOrderDto(Order order){

        OrderDto orderDto = new OrderDto();

        orderDto.setOrderId(order.getId());
        orderDto.setCartId(order.getCartId());
        orderDto.setOrderStatus(order.getStatus());
        orderDto.setTotalAmount(order.getTotalAmount());
        orderDto.setUserId(order.getUserId());
        orderDto.setPaymentLink(order.getPaymentLink());

        return orderDto;
    }
    
}
