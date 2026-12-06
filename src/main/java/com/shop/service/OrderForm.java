package com.shop.service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Данные получателя при оформлении заказа. */
public class OrderForm {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^[+0-9()\\-\\s]{6,25}$");

    private String customerName = "";
    private String phone = "";
    private String email = "";
    private String country = "";
    private String city = "";
    private String address = "";

    public static OrderForm from(HttpServletRequest req) {
        OrderForm f = new OrderForm();
        f.customerName = p(req, "customerName");
        f.phone = p(req, "phone");
        f.email = p(req, "email");
        f.country = p(req, "country");
        f.city = p(req, "city");
        f.address = p(req, "address");
        return f;
    }

    public static OrderForm of(com.shop.model.User u) {
        OrderForm f = new OrderForm();
        f.customerName = u.getFullName();
        f.phone = u.getPhone();
        f.email = u.getEmail();
        f.country = u.getCountry();
        f.city = u.getCity();
        return f;
    }

    private static String p(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public List<String> validate() {
        List<String> e = new ArrayList<>();
        if (customerName.isEmpty() || customerName.length() > 150) e.add("Укажите ФИО получателя.");
        if (!PHONE.matcher(phone).matches()) e.add("Введите контактный телефон (цифры, пробелы, + - ( )).");
        if (!EMAIL.matcher(email).matches() || email.length() > 150) e.add("Введите корректный e-mail.");
        if (country.isEmpty() || country.length() > 100) e.add("Укажите страну.");
        if (city.isEmpty() || city.length() > 100) e.add("Укажите город.");
        if (address.isEmpty() || address.length() > 250) e.add("Укажите адрес доставки (улица, дом, квартира).");
        return e;
    }

    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getCountry() { return country; }
    public String getCity() { return city; }
    public String getAddress() { return address; }
}
