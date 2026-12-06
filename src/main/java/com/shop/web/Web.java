package com.shop.web;

import com.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Общие помощники для сервлетов. */
public final class Web {

    private Web() { }

    public static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    public static long longParam(HttpServletRequest req, String name) {
        try {
            return Long.parseLong(param(req, name));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public static int intParam(HttpServletRequest req, String name, int def) {
        try {
            return Integer.parseInt(param(req, name));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static User currentUser(HttpServletRequest req) {
        return (User) req.getAttribute("user");
    }

    public static void forward(HttpServletRequest req, HttpServletResponse resp, String jsp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + jsp).forward(req, resp);
    }

    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    /** Сообщение, которое будет показано один раз после перенаправления. */
    public static void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }
}
