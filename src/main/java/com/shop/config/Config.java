package com.shop.config;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Настройки из application.properties. */
public final class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getResourceAsStream("/application.properties")) {
            if (in == null) throw new IllegalStateException("Файл application.properties не найден");
            PROPS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Не удалось прочитать application.properties", e);
        }
    }

    private Config() { }

    public static String get(String key) {
        return PROPS.getProperty(key);
    }

    public static int getInt(String key, int def) {
        try {
            return Integer.parseInt(PROPS.getProperty(key).trim());
        } catch (RuntimeException e) {
            return def;
        }
    }
}
