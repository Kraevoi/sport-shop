package com.shop.web;

import com.shop.dao.UserDao;
import com.shop.model.User;
import com.shop.util.Passwords;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** При первом запуске создаёт администратора и тестового покупателя. */
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            if (UserDao.countAll() == 0) {
                create("Администратор магазина", "Санкт-Петербург", "Россия", "+7 812 000-00-00", "admin@shop.local", "admin123", "ADMIN");
                create("Иван Петров", "Москва", "Россия", "+7 900 111-22-33", "ivan@shop.local", "123456", "USER");
                System.out.println("[sport-shop] Созданы учётные записи: admin@shop.local / admin123, ivan@shop.local / 123456");
            }
        } catch (RuntimeException e) {
            System.err.println("[sport-shop] Не удалось подключиться к базе данных. Проверьте application.properties, "
                    + "что SQL Server запущен и выполнены скрипты из папки sql: " + e.getMessage());
        }
    }

    private static void create(String name, String city, String country, String phone, String email,
                               String password, String role) {
        User u = new User();
        u.setFullName(name);
        u.setCity(city);
        u.setCountry(country);
        u.setPhone(phone);
        u.setEmail(email);
        u.setRole(role);
        UserDao.create(u, Passwords.hash(password));
    }
}
