package com.example.cafetalk;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class OrderHistory {
    private String orderId;
    private String date;
    private List<FoodItem> items;
    private double totalAmount;
    private int totalItems;
    private String status; // "pending", "completed", "preparing"
    private int orderNumber;

    public OrderHistory(List<FoodItem> cartItems, double totalAmount, int orderNumber) {
        this.orderId = generateOrderId();
        this.date = getCurrentDate();
        this.items = new ArrayList<>(cartItems);
        this.totalAmount = totalAmount;
        this.totalItems = calculateTotalItems(cartItems);
        this.status = "pending"; // Default status
        this.orderNumber = orderNumber;
    }

    private String generateOrderId() {
        Random random = new Random();
        // Generate a 6-digit random number between 100000 and 999999
        int token = 100000 + random.nextInt(900000);
        return String.valueOf(token);
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        return sdf.format(new Date());
    }

    private int calculateTotalItems(List<FoodItem> items) {
        int total = 0;
        for (FoodItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    // Getters and Setters
    public String getOrderId() { return orderId; }
    public String getDate() { return date; }
    public List<FoodItem> getItems() { return new ArrayList<>(items); }
    public double getTotalAmount() { return totalAmount; }
    public int getTotalItems() { return totalItems; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getOrderNumber() { return orderNumber; }
}