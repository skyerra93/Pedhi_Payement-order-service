package com.example.paymentorderservice.service;

import com.example.paymentorderservice.dto.CreateOrderRequest;
import com.example.paymentorderservice.dto.OrderResponse;
import com.example.paymentorderservice.dto.PageResponse;
import com.example.paymentorderservice.exception.InvalidStatusTransitionException;
import com.example.paymentorderservice.exception.OrderNotFoundException;
import com.example.paymentorderservice.model.Order;
import com.example.paymentorderservice.model.OrderStatus;
import org.springframework.stereotype.Service;

import java.util.*;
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

   /* public List<Order> findAll(){
        return new ArrayList<>(orders.values());
    }*/

    public PageResponse<OrderResponse> findAllPaged(
            int page,
            int size,
            String sortBy,
            String direction,
            OrderStatus status,
            String search
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        Comparator<Order> comparator = switch(sortBy){
            case "id"-> Comparator.comparing(Order::getId);
            case "price"-> Comparator.comparing(Order::getPrice);
            default -> throw new IllegalArgumentException("Sorting is allowed only by id/price");

        };
        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        } else if (!"asc".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException(
                    "Direction must be asc or desc"
            );
        }

        List<Order> filteredOrders = new ArrayList<>();
        String searchText = search == null ? "" : search.trim().toLowerCase();
        for (Order order : orders.values()) {
            boolean statusMatches =
                    status == null || order.getStatus() == status;
            boolean searchMatches =
                    searchText.isEmpty()
                            || order.getCustomerName().toLowerCase().contains(searchText)
                            || order.getProductName().toLowerCase().contains(searchText);

            if (statusMatches && searchMatches) {
                filteredOrders.add(order);
            }
        }

        List<Order> sortedOrders = filteredOrders;
        sortedOrders.sort(comparator);

        long totalElements = sortedOrders.size();
        int totalPages = totalElements == 0 ? 0:(int) Math.ceil((double) totalElements / size);

        long fromIndex = (long) page * size;
        List<OrderResponse> content;
        if (fromIndex >= totalElements) {
            content = List.of();
        } else {
            int from = (int) fromIndex;
            int to = (int) Math.min(fromIndex + size, totalElements);

            content = sortedOrders.subList(from, to)
                    .stream()
                    .map(OrderResponse::from)
                    .toList();
        }

        return new PageResponse<>(
                content,
                page,
                size,
                totalElements,
                totalPages
        );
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
