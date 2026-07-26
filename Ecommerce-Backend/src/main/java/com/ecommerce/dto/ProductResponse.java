package com.ecommerce.dto;

public class ProductResponse {

    private Long id;
    private String productName;
    private String description;
    private double price;
    private int stock;
    private String imageUrl;
    private String categoryName;

    public ProductResponse() {
    }

    public ProductResponse(Long id, String productName, String description,
                           double price, int stock,
                           String imageUrl, String categoryName) {

        this.id = id;
        this.productName = productName;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.categoryName = categoryName;
    }

    public Long getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCategoryName() {
        return categoryName;
    }
}