package com.shop.model;

public class SizeStock {
    private final String size;
    private final int stock;

    public SizeStock(String size, int stock) {
        this.size = size;
        this.stock = stock;
    }

    public String getSize() { return size; }
    public int getStock() { return stock; }
    public boolean isAvailable() { return stock > 0; }
}
