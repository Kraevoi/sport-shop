package com.shop.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Product {
    private long id;
    private String name = "";
    private String brand = "";
    private String description = "";
    private BigDecimal price;
    private long categoryId;
    private String categoryName;
    private String color = "";
    private String imageUrl;
    private boolean active = true;
    private int totalStock;
    private Timestamp createdAt;
    private List<SizeStock> sizes = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description == null ? "" : description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getTotalStock() { return totalStock; }
    public void setTotalStock(int totalStock) { this.totalStock = totalStock; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public List<SizeStock> getSizes() { return sizes; }
    public void setSizes(List<SizeStock> sizes) { this.sizes = sizes; }

    public boolean isInStock() { return totalStock > 0; }

    public int stockFor(String size) {
        for (SizeStock s : sizes) {
            if (s.getSize().equals(size)) return s.getStock();
        }
        return 0;
    }
}
