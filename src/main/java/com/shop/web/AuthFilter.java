package com.shop.web;

import com.shop.dao.UserDao;
import com.shop.model.User;
import com.shop.service.Cart;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Кодировка, определение текущего пользователя, защита кабинета и админ-панели. */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String path = req.getServletPath();
        boolean isStatic = path.startsWith("/css/") || path.startsWith("/img/") || path.startsWith("/uploads/");
        if (isStatic) {
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = null;
        if (session != null && session.getAttribute("uid") != null) {
            user = UserDao.findById((Long) session.getAttribute("uid"));
            if (user == null || user.isBlocked()) {
                boolean blocked = user != null;
                session.removeAttribute("uid");
                user = null;
                if (blocked) Web.flash(req, "Ваша учётная запись заблокирована администратором.");
            }
        }
        if (user != null) req.setAttribute("user", user);
        if (session != null) {
            Cart cart = (Cart) session.getAttribute("cart");
            req.setAttribute("cartCount", cart == null ? 0 : cart.getCount());
        }

        boolean needsLogin = path.startsWith("/account") || path.startsWith("/admin");
        if (needsLogin && user == null) {
            Web.redirect(req, resp, "/login");
            return;
        }
        if (path.startsWith("/admin") && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, resp);
    }
}
