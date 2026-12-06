package com.shop.web;

import com.shop.dao.ProductDao;
import com.shop.model.Product;
import com.shop.service.Cart;
import com.shop.service.ShopService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Корзина заказа: просмотр, добавление, изменение количества, удаление. */
@WebServlet(urlPatterns = {"/cart", "/cart/add", "/cart/update", "/cart/remove"})
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!req.getServletPath().equals("/cart")) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        req.setAttribute("cartView", ShopService.view(Cart.of(req.getSession())));
        Web.forward(req, resp, "cart.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cart cart = Cart.of(req.getSession());
        long productId = Web.longParam(req, "productId");
        String size = Web.param(req, "size");
        Product p = ProductDao.findById(productId);

        switch (req.getServletPath()) {
            case "/cart/add" -> {
                if (p == null || !p.isActive()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                if (size.isEmpty()) {
                    Web.flash(req, "Выберите размер.");
                    Web.redirect(req, resp, "/product?id=" + productId);
                    return;
                }
                int stock = p.stockFor(size);
                int qty = Math.max(1, Web.intParam(req, "qty", 1));
                if (stock <= 0) {
                    Web.flash(req, "Выбранного размера нет в наличии.");
                    Web.redirect(req, resp, "/product?id=" + productId);
                    return;
                }
                int limit = Math.min(stock, Cart.MAX_PER_LINE);
                int wanted = cart.qty(productId, size) + qty;
                cart.set(productId, size, Math.min(wanted, limit));
                if (wanted > limit) Web.flash(req, "Количество ограничено: в заказ можно добавить не более " + limit + " шт. этого размера.");
                Web.redirect(req, resp, "/cart");
            }
            case "/cart/update" -> {
                int qty = Web.intParam(req, "qty", 1);
                if (p != null) {
                    int limit = Math.min(p.stockFor(size), Cart.MAX_PER_LINE);
                    cart.set(productId, size, Math.min(qty, limit));
                }
                Web.redirect(req, resp, "/cart");
            }
            case "/cart/remove" -> {
                cart.remove(productId, size);
                Web.redirect(req, resp, "/cart");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
