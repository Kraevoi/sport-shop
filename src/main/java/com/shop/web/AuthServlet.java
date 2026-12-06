package com.shop.web;

import com.shop.dao.UserDao;
import com.shop.model.User;
import com.shop.util.Passwords;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/** Вход, регистрация и выход. Корзина сохраняется при входе. */
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (Web.currentUser(req) != null) {
            Web.redirect(req, resp, "/catalog");
            return;
        }
        if (req.getServletPath().equals("/register")) {
            req.setAttribute("form", new UserForm());
            Web.forward(req, resp, "register.jsp");
        } else if (req.getServletPath().equals("/login")) {
            moveFlashToError(req);
            req.setAttribute("next", Web.param(req, "next"));
            Web.forward(req, resp, "login.jsp");
        } else {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/login" -> login(req, resp);
            case "/register" -> register(req, resp);
            case "/logout" -> {
                HttpSession s = req.getSession(false);
                if (s != null) s.removeAttribute("uid");
                Web.redirect(req, resp, "/catalog");
            }
            default -> resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    private void moveFlashToError(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute("flash") != null) {
            req.setAttribute("error", s.getAttribute("flash"));
            s.removeAttribute("flash");
        }
    }

    private void signIn(HttpServletRequest req, long userId) {
        HttpSession session = req.getSession(true);
        req.changeSessionId();
        session.setAttribute("uid", userId);
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Web.param(req, "email");
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");
        User u = email.isEmpty() ? null : UserDao.findByEmail(email);
        String error = null;
        if (u == null || !Passwords.verify(password, u.getPasswordHash())) error = "Неверный e-mail или пароль.";
        else if (u.isBlocked()) error = "Учётная запись заблокирована администратором.";
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("email", email);
            Web.forward(req, resp, "login.jsp");
            return;
        }
        signIn(req, u.getId());
        String next = Web.param(req, "next");
        Web.redirect(req, resp, next.equals("/cart") || next.equals("/checkout") ? next : (u.isAdmin() ? "/admin" : "/catalog"));
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserForm form = UserForm.from(req);
        List<String> errors = form.validate(true, 0);
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.setAttribute("form", form);
            Web.forward(req, resp, "register.jsp");
            return;
        }
        User u = new User();
        form.applyTo(u);
        long id = UserDao.create(u, Passwords.hash(form.getPassword()));
        signIn(req, id);
        Web.flash(req, "Регистрация завершена. Добро пожаловать!");
        Web.redirect(req, resp, "/catalog");
    }
}
