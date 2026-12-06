package com.shop.config;

/** Ошибка работы с базой данных. */
public class DbException extends RuntimeException {
    public DbException(Throwable cause) {
        super("Ошибка базы данных: " + cause.getMessage(), cause);
    }
}
