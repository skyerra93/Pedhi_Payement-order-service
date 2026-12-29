package com.example.paymentorderservice.dto;

import com.example.paymentorderservice.model.Order;
import com.example.paymentorderservice.model.OrderStatus;

import java.math.BigDecimal;

public record OrderResponse(
        Long id,
        String customerName,
        String productName,
        int quantity,
        BigDecimal price,
        OrderStatus status
) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerName(),
                order.getProductName(),
                order.getQuantity(),
                order.getPrice(),
                order.getStatus()
        );
    }
}
