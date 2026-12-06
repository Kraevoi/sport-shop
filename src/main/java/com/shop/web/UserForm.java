package com.shop.web;

import com.shop.dao.UserDao;
import com.shop.model.User;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Данные формы регистрации и профиля с проверкой. */
public class UserForm {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^[+0-9()\\-\\s]{6,25}$");

    private String fullName = "";
    private String city = "";
    private String country = "";
    private String phone = "";
    private String email = "";
    private String password = "";
    private String password2 = "";

    public static UserForm from(HttpServletRequest req) {
        UserForm f = new UserForm();
        f.fullName = Web.param(req, "fullName");
        f.city = Web.param(req, "city");
        f.country = Web.param(req, "country");
        f.phone = Web.param(req, "phone");
        f.email = Web.param(req, "email");
        f.password = req.getParameter("password") == null ? "" : req.getParameter("password");
        f.password2 = req.getParameter("password2") == null ? "" : req.getParameter("password2");
        return f;
    }

    public static UserForm of(User u) {
        UserForm f = new UserForm();
        f.fullName = u.getFullName();
        f.city = u.getCity();
        f.country = u.getCountry();
        f.phone = u.getPhone();
        f.email = u.getEmail();
        return f;
    }

    public List<String> validate(boolean passwordRequired, long exceptUserId) {
        List<String> errors = new ArrayList<>();
        if (fullName.isEmpty() || fullName.length() > 150) errors.add("Укажите ФИО (до 150 символов).");
        if (city.isEmpty() || city.length() > 100) errors.add("Укажите город.");
        if (country.isEmpty() || country.length() > 100) errors.add("Укажите страну.");
        if (!PHONE.matcher(phone).matches()) errors.add("Введите контактный телефон (цифры, пробелы, + - ( )).");
        if (!EMAIL.matcher(email).matches() || email.length() > 150) errors.add("Введите корректный e-mail.");
        if (passwordRequired) {
            if (password.length() < 6) errors.add("Пароль должен содержать не меньше 6 символов.");
            else if (!password.equals(password2)) errors.add("Пароли не совпадают.");
        }
        if (errors.isEmpty() && UserDao.emailExists(email, exceptUserId)) {
            errors.add("Пользователь с таким e-mail уже зарегистрирован.");
        }
        return errors;
    }

    public void applyTo(User u) {
        u.setFullName(fullName);
        u.setCity(city);
        u.setCountry(country);
        u.setPhone(phone);
        u.setEmail(email);
    }

    public String getFullName() { return fullName; }
    public String getCity() { return city; }
    public String getCountry() { return country; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
}
