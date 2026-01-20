package com.example.scaler.orderservice.models;

import java.math.BigDecimal;

import com.example.scaler.orderservice.models.enums.OrderStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "orders",
    indexes = {
        @Index(
            name = "idx_idempotency_key",
            columnList = "idempotencyKey",
            unique = true
        )
    }
)
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long cartId;

    private Long totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Column(nullable = false, unique = true)
    private String idempotencyKey;

    private String paymentLink;

}

