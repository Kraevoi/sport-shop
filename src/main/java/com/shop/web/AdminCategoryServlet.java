package com.shop.web;

import com.shop.dao.CategoryDao;
import com.shop.model.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Администрирование категорий: добавление, изменение, удаление. */
@WebServlet("/admin/categories/*")
public class AdminCategoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (path) {
            case "/new" -> {
                req.setAttribute("category", new Category());
                Web.forward(req, resp, "admin/category-form.jsp");
            }
            case "/edit" -> {
                Category c = CategoryDao.findById(Web.longParam(req, "id"));
                if (c == null) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
                req.setAttribute("category", c);
                Web.forward(req, resp, "admin/category-form.jsp");
            }
            default -> {
                req.setAttribute("categories", CategoryDao.findAll());
                Web.forward(req, resp, "admin/categories.jsp");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        switch (path) {
            case "/save" -> save(req, resp);
            case "/delete" -> {
                Category c = CategoryDao.findById(Web.longParam(req, "id"));
                if (c == null) Web.flash(req, "Категория не найдена.");
                else if (c.getProductCount() > 0) {
                    Web.flash(req, "Нельзя удалить категорию «" + c.getName() + "»: в ней есть товары ("
                            + c.getProductCount() + "). Сначала перенесите или удалите их.");
                } else {
                    CategoryDao.delete(c.getId());
                    Web.flash(req, "Категория удалена: " + c.getName());
                }
                Web.redirect(req, resp, "/admin/categories");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void save(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Category c = new Category();
        c.setId(Web.longParam(req, "id"));
        c.setName(Web.param(req, "name"));
        c.setDescription(Web.param(req, "description"));

        List<String> errors = new ArrayList<>();
        if (c.getName().isEmpty() || c.getName().length() > 100) errors.add("Укажите название категории (до 100 символов).");
        else if (CategoryDao.nameExists(c.getName(), c.getId())) errors.add("Категория с таким названием уже существует.");
        if (c.getDescription().length() > 300) errors.add("Описание не должно превышать 300 символов.");
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.setAttribute("category", c);
            Web.forward(req, resp, "admin/category-form.jsp");
            return;
        }
        String description = c.getDescription().isEmpty() ? null : c.getDescription();
        if (c.getId() == 0) {
            CategoryDao.create(c.getName(), description);
            Web.flash(req, "Категория добавлена: " + c.getName());
        } else {
            CategoryDao.update(c.getId(), c.getName(), description);
            Web.flash(req, "Изменения сохранены: " + c.getName());
        }
        Web.redirect(req, resp, "/admin/categories");
    }
}
