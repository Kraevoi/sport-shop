package com.shop.service;

import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/** Корзина заказа, хранится в сессии (работает и для гостей). Ключ позиции: «идентификатор|размер». */
public class Cart implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final int MAX_PER_LINE = 10;

    private final Map<String, Integer> lines = new LinkedHashMap<>();

    public static Cart of(HttpSession session) {
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    public static String key(long productId, String size) {
        return productId + "|" + size;
    }

    public Map<String, Integer> getLines() {
        return lines;
    }

    public void add(long productId, String size, int qty) {
        lines.merge(key(productId, size), qty, Integer::sum);
    }

    public void set(long productId, String size, int qty) {
        if (qty <= 0) lines.remove(key(productId, size));
        else lines.put(key(productId, size), qty);
    }

    public void remove(long productId, String size) {
        lines.remove(key(productId, size));
    }

    public int qty(long productId, String size) {
        return lines.getOrDefault(key(productId, size), 0);
    }

    public void clear() {
        lines.clear();
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /** Общее количество единиц товара. */
    public int getCount() {
        int n = 0;
        for (int q : lines.values()) n += q;
        return n;
    }
}
