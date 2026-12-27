package com.example.paymentorderservice.dto;

import jakarta.validation.constraints.NotBlank;

public record  UpdateOrderStatusRequest (
        @NotBlank(message = "Status is required")
        String status) {
}

