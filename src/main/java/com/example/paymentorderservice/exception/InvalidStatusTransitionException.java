package com.example.paymentorderservice.exception;

import com.example.paymentorderservice.model.OrderStatus;


public class InvalidStatusTransitionException extends RuntimeException {

    private final OrderStatus currentStatus;
    private final OrderStatus newStatus;

    public InvalidStatusTransitionException( OrderStatus currentStatus, OrderStatus newStatus) {
        super("Cannot change order status from " + currentStatus + " to " + newStatus);
        this.currentStatus = currentStatus;
        this.newStatus = newStatus;
    }

public OrderStatus getCurrentStatus() {
        return currentStatus;
    }
    public OrderStatus getNewStatus() {
        return newStatus;
    }
    }

