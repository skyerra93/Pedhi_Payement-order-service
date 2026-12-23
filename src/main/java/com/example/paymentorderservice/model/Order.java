package com.example.paymentorderservice.model;

import java.math.BigDecimal;

public class Order {

    private Long id;
    private String customerName;
    private String productName;
    private int quantity;
    private BigDecimal price;
    private String status;

    public Order() {
    }
    public Order(Long id, String customerName, String productName, int quantity, BigDecimal price, String status) {
        this.id = id;
        this.customerName = customerName;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.status = status;
    }

    public Long getId() {
        return id;
    }


    public String getCustomerName() {
        return customerName;
    }


    public String getProductName() {
        return productName;
    }


    public int getQuantity() {
        return quantity;
    }


    public BigDecimal getPrice() {
        return price;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
