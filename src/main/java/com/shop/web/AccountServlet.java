package com.shop.web;

import com.shop.dao.OrderDao;
import com.shop.dao.UserDao;
import com.shop.model.User;
import com.shop.util.Passwords;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/** Кабинет покупателя: личные данные, смена пароля, история заказов (только просмотр). */
@WebServlet(urlPatterns = {"/account", "/account/profile", "/account/password"})
public class AccountServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!req.getServletPath().equals("/account")) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        show(req, resp, UserForm.of(Web.currentUser(req)), null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = Web.currentUser(req);
        if (req.getServletPath().equals("/account/profile")) {
            UserForm form = UserForm.from(req);
            List<String> errors = form.validate(false, user.getId());
            if (!errors.isEmpty()) {
                show(req, resp, form, errors, null);
                return;
            }
            form.applyTo(user);
            UserDao.updateProfile(user);
            Web.flash(req, "Личные данные сохранены.");
            Web.redirect(req, resp, "/account");
        } else if (req.getServletPath().equals("/account/password")) {
            String current = req.getParameter("current") == null ? "" : req.getParameter("current");
            String pw = req.getParameter("password") == null ? "" : req.getParameter("password");
            String pw2 = req.getParameter("password2") == null ? "" : req.getParameter("password2");
            String error = null;
            if (!Passwords.verify(current, user.getPasswordHash())) error = "Текущий пароль указан неверно.";
            else if (pw.length() < 6) error = "Новый пароль должен содержать не меньше 6 символов.";
            else if (!pw.equals(pw2)) error = "Новые пароли не совпадают.";
            if (error != null) {
                show(req, resp, UserForm.of(user), null, error);
                return;
            }
            UserDao.updatePassword(user.getId(), Passwords.hash(pw));
            Web.flash(req, "Пароль изменён.");
            Web.redirect(req, resp, "/account");
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse resp, UserForm form, List<String> errors,
                      String passwordError) throws ServletException, IOException {
        req.setAttribute("form", form);
        req.setAttribute("errors", errors);
        req.setAttribute("passwordError", passwordError);
        req.setAttribute("orders", OrderDao.findByUser(Web.currentUser(req).getId()));
        Web.forward(req, resp, "account.jsp");
    }
}
