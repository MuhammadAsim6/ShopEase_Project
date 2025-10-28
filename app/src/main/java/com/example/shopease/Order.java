package com.example.shopease;

public class Order {
    private int orderId;
    private int userId;
    private String orderStatus;
    private double totalAmount;
    private String orderDate;
    private String shippingAddress;

    public Order(int orderId, int userId, String orderStatus, double totalAmount, String orderDate, String shippingAddress) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderStatus = orderStatus;
        this.totalAmount = totalAmount;
        this.orderDate = orderDate;
        this.shippingAddress = shippingAddress;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getUserId() {
        return userId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }
}