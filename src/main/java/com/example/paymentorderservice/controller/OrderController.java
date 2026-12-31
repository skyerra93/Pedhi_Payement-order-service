package com.example.paymentorderservice.controller;

import com.example.paymentorderservice.dto.CreateOrderRequest;
import com.example.paymentorderservice.dto.OrderResponse;
import com.example.paymentorderservice.dto.PageResponse;
import com.example.paymentorderservice.dto.UpdateOrderStatusRequest;
import com.example.paymentorderservice.exception.OrderNotFoundException;
import com.example.paymentorderservice.model.Order;
import com.example.paymentorderservice.model.OrderStatus;
import com.example.paymentorderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }


    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request
            ){

        Order created = orderService.createOrder(request);
        OrderResponse response = OrderResponse.from(created);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id){
        return orderService.findById(id)
                .map(OrderResponse::from)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    /*@GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders(){
        List<OrderResponse> orders = orderService.findAll()
                .stream().map(OrderResponse::from).toList();
        return ResponseEntity.ok(orders);
    }*/

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ){
        Order updatedOrder = orderService.updateStatus(id, request.status());
        return ResponseEntity.ok(OrderResponse.from(updatedOrder));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long id) {
        Order cancelledOrder = orderService.cancelOrder(id);
        return ResponseEntity.ok(OrderResponse.from(cancelledOrder));
    }

    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String search
    ) {
        String[] sortParts = sort.split(",", 2);

        if (sortParts.length != 2) {
            throw new IllegalArgumentException(
                    "Sort must look like price,desc"
            );
        }

        PageResponse<OrderResponse> response =
                orderService.findAllPaged(
                        page,
                        size,
                        sortParts[0].trim(),
                        sortParts[1].trim(),
                        status,
                        search
                );

        return ResponseEntity.ok(response);
    }


}
