package com.shop.web;

import com.shop.dao.OrderDao;
import com.shop.model.Order;
import com.shop.model.User;
import com.shop.service.Cart;
import com.shop.service.CartView;
import com.shop.service.OrderForm;
import com.shop.service.ShopException;
import com.shop.service.ShopService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Оформление заказа (для гостей и покупателей) и страница заказа. */
@WebServlet(urlPatterns = {"/checkout", "/order"})
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/order")) {
            order(req, resp);
            return;
        }
        CartView view = ShopService.view(Cart.of(req.getSession()));
        if (view.isEmpty()) {
            Web.redirect(req, resp, "/cart");
            return;
        }
        User user = Web.currentUser(req);
        req.setAttribute("cartView", view);
        req.setAttribute("form", user == null ? new OrderForm() : OrderForm.of(user));
        Web.forward(req, resp, "checkout.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cart cart = Cart.of(req.getSession());
        OrderForm form = OrderForm.from(req);
        List<String> errors = form.validate();
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.setAttribute("form", form);
            req.setAttribute("cartView", ShopService.view(cart));
            Web.forward(req, resp, "checkout.jsp");
            return;
        }
        User user = Web.currentUser(req);
        try {
            long orderId = ShopService.placeOrder(cart, user == null ? null : user.getId(), form);
            rememberOrder(req.getSession(), orderId);
            Web.redirect(req, resp, "/order?id=" + orderId);
        } catch (ShopException e) {
            Web.flash(req, e.getMessage());
            Web.redirect(req, resp, "/cart");
        }
    }

    @SuppressWarnings("unchecked")
    private void rememberOrder(HttpSession session, long orderId) {
        Set<Long> mine = (Set<Long>) session.getAttribute("myOrders");
        if (mine == null) mine = new HashSet<>();
        mine.add(orderId);
        session.setAttribute("myOrders", mine);
    }

    @SuppressWarnings("unchecked")
    private void order(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Order o = OrderDao.findById(Web.longParam(req, "id"));
        User user = Web.currentUser(req);
        HttpSession session = req.getSession(false);
        Set<Long> mine = session == null ? null : (Set<Long>) session.getAttribute("myOrders");
        boolean allowed = o != null && ((mine != null && mine.contains(o.getId()))
                || (user != null && (user.isAdmin() || (o.getUserId() != null && o.getUserId() == user.getId()))));
        if (!allowed) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("order", o);
        Web.forward(req, resp, "order.jsp");
    }
}
