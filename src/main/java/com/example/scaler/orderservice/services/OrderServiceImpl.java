package com.example.scaler.orderservice.services;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.scaler.orderservice.clients.CartClient;
import com.example.scaler.orderservice.clients.PaymentClient;
import com.example.scaler.orderservice.dtos.CartServiceApiResponseDto;
import com.example.scaler.orderservice.dtos.CartSnapshot;
import com.example.scaler.orderservice.dtos.PaymentServiceOrderDto;
import com.example.scaler.orderservice.dtos.PaymentServiceRequestDto;
import com.example.scaler.orderservice.dtos.PaymentServiceResponseDto;
import com.example.scaler.orderservice.exceptions.NoActiveCartFoundException;
import com.example.scaler.orderservice.models.Order;
import com.example.scaler.orderservice.models.enums.OrderStatus;
import com.example.scaler.orderservice.models.enums.PaymentStatus;
import com.example.scaler.orderservice.repositories.OrderRepository;
import com.example.scaler.orderservice.services.adapters.CartToOrderAdapter;

import feign.FeignException;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final CartToOrderAdapter cartToOrderAdapter;

    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    private final PaymentClient paymentClient;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            CartClient cartClient,
            CartToOrderAdapter cartToOrderAdapter, PaymentClient paymentClient) {
        this.orderRepository = orderRepository;
        this.cartClient = cartClient;
        this.cartToOrderAdapter = cartToOrderAdapter;
        this.paymentClient = paymentClient;
    }

    @Override
    public Order checkout(Long userId) throws NoActiveCartFoundException {

        CartServiceApiResponseDto cartApiResponseDto;
        try {

            cartApiResponseDto = cartClient.getActiveCart();

        } catch (FeignException.NotFound e) {
            throw new NoActiveCartFoundException("No active cart found");
        }
        // ResponseEntity<CartServiceApiResponseDto> response =
        // cartClient.getActiveCart();

        // if (response.getStatusCode() == HttpStatus.NOT_FOUND) {
        // throw new NoActiveCartFoundException("No active cart found");
        // }

        // CartServiceApiResponseDto cartApiResponseDto = response.getBody();

        CartSnapshot cartSnapshot = cartToOrderAdapter.convertToCartSnapshot(cartApiResponseDto);

        String idempotencyKey = "checkout-" + userId + "-" + cartSnapshot.getCartId();

        Optional<Order> existing = orderRepository.findByIdempotencyKey(idempotencyKey);

        if (existing.isPresent()) {
            return existing.get();
        }

        Order order = new Order();
        order.setUserId(cartSnapshot.getUserId());
        order.setCartId(cartSnapshot.getCartId());
        order.setTotalAmount(cartSnapshot.getTotalAmount());
        order.setStatus(OrderStatus.CREATED);
        order.setIdempotencyKey(idempotencyKey);

        orderRepository.save(order);

        cartClient.updateActiveCartStatus();

        Order paymentOrder = initiatePayment(order);

        return paymentOrder;
    }

    private Order initiatePayment(Order order) {

        order.setStatus(OrderStatus.PAYMENT_PENDING);
        orderRepository.save(order);

        try {
            PaymentServiceRequestDto paymentServiceRequestDto = PaymentServiceRequestDto.fromOrder(order);
            PaymentServiceResponseDto paymentServiceResponseDto = paymentClient
                    .generatePaymentLink(paymentServiceRequestDto);
            order.setStatus(OrderStatus.PAYMENT_PENDING);
            order.setPaymentLink(paymentServiceResponseDto.getPaymentLink());
        } catch (FeignException ex) {
            order.setStatus(OrderStatus.FAILED);
            throw ex;
        }
        return orderRepository.save(order);
    }

    // @Override
    // public Order retryPayment(Long orderId) {

    // Order order = orderRepository.findById(orderId)
    // .orElseThrow(() -> new RuntimeException("Order not found"));

    // if (order.getStatus() != OrderStatus.FAILED) {
    // throw new IllegalStateException("Retry not allowed");
    // }

    // return initiatePayment(order);
    // }

    @Override
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Override
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    public Order updateOrderStatus(PaymentServiceOrderDto paymentServiceOrderDto) {
        
        Order order = getOrderById(paymentServiceOrderDto.getOrderId());
        if (paymentServiceOrderDto.getPaymentStatus()==PaymentStatus.SUCCESS){
            order.setStatus(OrderStatus.PAID);
        }
        else{
            order.setStatus(OrderStatus.FAILED);
        }
        
        return orderRepository.save(order);
    }

    
}
