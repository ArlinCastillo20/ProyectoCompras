package com.example.myapplicationcompras.models;

public class ShoppingItem {
    private long id;
    private String productName;
    private String status; // "PENDING" or "PURCHASED"
    private long date;

    public ShoppingItem() {}

    public ShoppingItem(String productName, String status, long date) {
        this.productName = productName;
        this.status = status;
        this.date = date;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }
}
