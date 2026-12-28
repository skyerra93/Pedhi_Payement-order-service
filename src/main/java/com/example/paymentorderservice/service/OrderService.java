package com.example.paymentorderservice.service;

import com.example.paymentorderservice.dto.CreateOrderRequest;
import com.example.paymentorderservice.exception.InvalidStatusTransitionException;
import com.example.paymentorderservice.exception.OrderNotFoundException;
import com.example.paymentorderservice.model.Order;
import com.example.paymentorderservice.model.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {

    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public Order createOrder(CreateOrderRequest request) {
        Long id = idSequence.getAndIncrement();
        Order order = new Order(id, request.customerName(), request.productName(), request.quantity(), request.price(), OrderStatus.CREATED);
        orders.put(id, order);
        return order;
    }

    public Optional<Order> findById(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public List<Order> findAll(){
        return new ArrayList<>(orders.values());
    }

    public Order updateStatus(Long id, OrderStatus  status) {
        Order order =  orders.get(id);

    if(order == null){
        throw new OrderNotFoundException(id);
    }

        if (!isValidTransition(order.getStatus(), status)) {
            throw new InvalidStatusTransitionException(
                    order.getStatus(), status);
        }
        order.setStatus(status);
        return order;
    }

    private boolean isValidTransition(
            OrderStatus currentStatus,
            OrderStatus newStatus) {

        return switch (currentStatus) {
            case CREATED -> newStatus == OrderStatus.PAID
                    || newStatus == OrderStatus.CANCELLED;
            case PAID -> newStatus == OrderStatus.SHIPPED
                    || newStatus == OrderStatus.CANCELLED;
            case SHIPPED -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    public Order cancelOrder(Long id){
        return updateStatus(id, OrderStatus.CANCELLED);
    }
}
