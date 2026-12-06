package com.shop.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartView {
    private final List<CartLine> lines = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();

    public List<CartLine> getLines() { return lines; }
    public List<String> getWarnings() { return warnings; }
    public boolean isEmpty() { return lines.isEmpty(); }

    public BigDecimal getTotal() {
        BigDecimal t = BigDecimal.ZERO;
        for (CartLine l : lines) t = t.add(l.getLineTotal());
        return t;
    }

    public int getCount() {
        int n = 0;
        for (CartLine l : lines) n += l.getQuantity();
        return n;
    }
}
