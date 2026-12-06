package com.shop.service;

/** Ошибка бизнес-логики с текстом, понятным пользователю. */
public class ShopException extends Exception {
    public ShopException(String message) {
        super(message);
    }
}
