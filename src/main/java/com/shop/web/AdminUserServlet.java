package com.shop.web;

import com.shop.dao.OrderDao;
import com.shop.dao.UserDao;
import com.shop.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Администрирование пользователей: просмотр, блокировка, удаление. */
@WebServlet("/admin/users/*")
public class AdminUserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        if (path.equals("/view")) {
            User u = UserDao.findById(Web.longParam(req, "id"));
            if (u == null) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            req.setAttribute("target", u);
            req.setAttribute("orders", OrderDao.findByUser(u.getId()));
            Web.forward(req, resp, "admin/user-view.jsp");
            return;
        }
        String q = Web.param(req, "q");
        req.setAttribute("q", q);
        req.setAttribute("users", UserDao.search(q));
        req.setAttribute("total", UserDao.countAll());
        req.setAttribute("blockedCount", UserDao.countBlocked());
        Web.forward(req, resp, "admin/users.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = Web.currentUser(req);
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        long id = Web.longParam(req, "id");
        User target = UserDao.findById(id);
        String back = "1".equals(Web.param(req, "fromView")) ? "/admin/users/view?id=" + id : "/admin/users";

        switch (path) {
            case "/block" -> {
                boolean block = "1".equals(Web.param(req, "blocked"));
                if (target == null) Web.flash(req, "Пользователь не найден.");
                else if (id == me.getId()) Web.flash(req, "Нельзя заблокировать собственную учётную запись.");
                else {
                    UserDao.setBlocked(id, block);
                    Web.flash(req, (block ? "Пользователь заблокирован: " : "Пользователь разблокирован: ") + target.getEmail());
                }
                Web.redirect(req, resp, back);
            }
            case "/delete" -> {
                if (target == null) Web.flash(req, "Пользователь не найден.");
                else if (id == me.getId()) Web.flash(req, "Нельзя удалить собственную учётную запись.");
                else {
                    UserDao.delete(id);
                    Web.flash(req, "Пользователь удалён: " + target.getEmail());
                }
                Web.redirect(req, resp, "/admin/users");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
