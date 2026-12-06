package com.shop.web;

import com.shop.dao.CategoryDao;
import com.shop.dao.ProductDao;
import com.shop.dao.ProductFilter;
import com.shop.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Каталог с поиском и страница товара. Доступны без регистрации. */
@WebServlet(urlPatterns = {"", "/catalog", "/product"})
public class CatalogServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/product" -> product(req, resp);
            case "/catalog" -> catalog(req, resp);
            default -> Web.redirect(req, resp, "/catalog");
        }
    }

    private void catalog(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ProductFilter filter = ProductFilter.from(req);
        req.setAttribute("filter", filter);
        req.setAttribute("result", ProductDao.search(filter));
        req.setAttribute("categories", CategoryDao.findAll());
        req.setAttribute("brands", ProductDao.brands());
        req.setAttribute("colors", ProductDao.colors());
        req.setAttribute("sizes", ProductDao.sizes());
        Web.forward(req, resp, "catalog.jsp");
    }

    private void product(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Product p = ProductDao.findById(Web.longParam(req, "id"));
        boolean admin = Web.currentUser(req) != null && Web.currentUser(req).isAdmin();
        if (p == null || (!p.isActive() && !admin)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("product", p);
        req.setAttribute("variants", ProductDao.sameModel(p));
        Web.forward(req, resp, "product.jsp");
    }
}
