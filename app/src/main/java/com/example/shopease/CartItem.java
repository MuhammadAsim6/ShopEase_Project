package com.example.shopease;

public class CartItem {
    private String productName;
    private double price;
    private int quantity;
    private int cartItemId;
    private String imageUrl;
    private int productId;

    public CartItem(String productName, double price, int quantity, int cartItemId, String imageUrl, int productId) {
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
        this.cartItemId = cartItemId;
        this.imageUrl = imageUrl;
        this.productId = productId;
    }

    // Getters and setters
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(int cartItemId) {
        this.cartItemId = cartItemId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }
}