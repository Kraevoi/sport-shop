package com.shop.service;

import com.shop.model.Product;
import java.math.BigDecimal;

/** Позиция корзины для показа: товар, размер, количество и остаток на складе. */
public class CartLine {
    private final Product product;
    private final String size;
    private final int quantity;
    private final int stock;

    public CartLine(Product product, String size, int quantity, int stock) {
        this.product = product;
        this.size = size;
        this.quantity = quantity;
        this.stock = stock;
    }

    public Product getProduct() { return product; }
    public String getSize() { return size; }
    public int getQuantity() { return quantity; }
    public int getStock() { return stock; }
    public BigDecimal getLineTotal() { return product.getPrice().multiply(BigDecimal.valueOf(quantity)); }
}
