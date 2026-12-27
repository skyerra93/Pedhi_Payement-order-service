package com.example.paymentorderservice.dto;

import com.example.paymentorderservice.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record  UpdateOrderStatusRequest (
        @NotNull(message = "Status is required")
        OrderStatus status) {
}

