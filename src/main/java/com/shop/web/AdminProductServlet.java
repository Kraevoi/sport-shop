package com.shop.web;

import com.shop.dao.CategoryDao;
import com.shop.dao.ProductDao;
import com.shop.model.Product;
import com.shop.model.SizeStock;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Администрирование товаров: добавление, изменение, скрытие и удаление. */
@WebServlet(urlPatterns = {"/admin", "/admin/products/*"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class AdminProductServlet extends HttpServlet {

    private static final List<String> CLOTHING = List.of("XS", "S", "M", "L", "XL", "XXL");
    private static final List<String> SHOES = List.of("38", "39", "40", "41", "42", "43", "44", "45", "46");
    private static final List<String> ONE = List.of("ONE");
    private static final Set<String> IMAGE_EXT = Set.of("jpg", "jpeg", "png", "webp", "gif");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/admin")) {
            Web.redirect(req, resp, "/admin/products");
            return;
        }
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (path) {
            case "/new" -> form(req, resp, new Product(), stocksOf(null), null);
            case "/edit" -> {
                Product p = ProductDao.findById(Web.longParam(req, "id"));
                if (p == null) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
                form(req, resp, p, stocksOf(p), null);
            }
            default -> {
                String q = Web.param(req, "q");
                req.setAttribute("q", q);
                req.setAttribute("products", ProductDao.findAllAdmin(q));
                Web.forward(req, resp, "admin/products.jsp");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        switch (path) {
            case "/save" -> save(req, resp);
            case "/toggle" -> {
                Product p = ProductDao.findById(Web.longParam(req, "id"));
                if (p != null) {
                    ProductDao.setActive(p.getId(), !p.isActive());
                    Web.flash(req, p.isActive() ? "Товар скрыт из каталога: " + p.getName() : "Товар опубликован: " + p.getName());
                }
                Web.redirect(req, resp, "/admin/products");
            }
            case "/delete" -> {
                Product p = ProductDao.findById(Web.longParam(req, "id"));
                if (p != null) {
                    ProductDao.delete(p.getId());
                    Web.flash(req, "Товар удалён: " + p.getName());
                }
                Web.redirect(req, resp, "/admin/products");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private static Map<String, Integer> stocksOf(Product p) {
        Map<String, Integer> m = new LinkedHashMap<>();
        if (p != null) for (SizeStock s : p.getSizes()) m.put(s.getSize(), s.getStock());
        return m;
    }

    private void form(HttpServletRequest req, HttpServletResponse resp, Product p, Map<String, Integer> stocks,
                      List<String> errors) throws ServletException, IOException {
        req.setAttribute("product", p);
        req.setAttribute("stocks", stocks);
        req.setAttribute("errors", errors);
        req.setAttribute("categories", CategoryDao.findAll());
        req.setAttribute("brands", ProductDao.brands());
        req.setAttribute("clothingSizes", CLOTHING);
        req.setAttribute("shoeSizes", SHOES);
        req.setAttribute("oneSize", ONE);
        Web.forward(req, resp, "admin/product-form.jsp");
    }

    private void save(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long id = Web.longParam(req, "id");
        Product p = id == 0 ? new Product() : ProductDao.findById(id);
        if (p == null) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }

        List<String> errors = new ArrayList<>();
        p.setName(Web.param(req, "name"));
        p.setBrand(Web.param(req, "brand"));
        p.setColor(Web.param(req, "color"));
        p.setDescription(Web.param(req, "description"));
        p.setCategoryId(Web.longParam(req, "categoryId"));
        p.setActive("1".equals(Web.param(req, "active")));

        if (p.getName().isEmpty() || p.getName().length() > 150) errors.add("Укажите название товара (до 150 символов).");
        if (p.getBrand().isEmpty() || p.getBrand().length() > 80) errors.add("Укажите бренд (до 80 символов).");
        if (p.getColor().isEmpty() || p.getColor().length() > 40) errors.add("Укажите цвет (до 40 символов).");
        if (p.getDescription().length() > 2000) errors.add("Описание не должно превышать 2000 символов.");
        if (CategoryDao.findById(p.getCategoryId()) == null) errors.add("Выберите категорию.");

        try {
            BigDecimal price = new BigDecimal(Web.param(req, "price").replace(',', '.').replace(" ", ""));
            if (price.signum() <= 0 || price.compareTo(new BigDecimal("9999999")) > 0) throw new NumberFormatException();
            p.setPrice(price.setScale(2, java.math.RoundingMode.HALF_UP));
        } catch (NumberFormatException e) {
            errors.add("Укажите цену — положительное число.");
            if (p.getPrice() == null) p.setPrice(BigDecimal.ZERO);
        }

        Map<String, Integer> stocks = new LinkedHashMap<>();
        List<String> all = new ArrayList<>(CLOTHING);
        all.addAll(SHOES);
        all.addAll(ONE);
        for (String size : all) {
            String v = Web.param(req, "stock_" + size);
            if (v.isEmpty()) continue;
            try {
                int n = Integer.parseInt(v);
                if (n < 0 || n > 9999) throw new NumberFormatException();
                stocks.put(size, n);
            } catch (NumberFormatException e) {
                errors.add("Остаток для размера " + size + " должен быть целым числом от 0 до 9999.");
            }
        }
        if (stocks.isEmpty() && errors.isEmpty()) errors.add("Укажите хотя бы один размер с остатком на складе.");

        if ("1".equals(Web.param(req, "removeImage"))) p.setImageUrl(null);
        try {
            Part image = req.getPart("image");
            if (image != null && image.getSize() > 0) {
                String ext = extension(image.getSubmittedFileName());
                if (!IMAGE_EXT.contains(ext)) errors.add("Фотография должна быть в формате JPG, PNG, WEBP или GIF.");
                else if (errors.isEmpty()) p.setImageUrl(storeImage(image, ext));
            }
        } catch (IllegalStateException e) {
            errors.add("Файл слишком большой: максимальный размер фотографии — 5 МБ.");
        }

        if (!errors.isEmpty()) {
            form(req, resp, p, stocks, errors);
            return;
        }
        boolean isNew = p.getId() == 0;
        ProductDao.save(p, stocks);
        Web.flash(req, (isNew ? "Товар добавлен: " : "Изменения сохранены: ") + p.getName());
        Web.redirect(req, resp, "/admin/products");
    }

    private static String extension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "";
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private static String storeImage(Part part, String ext) throws IOException {
        Path dir = UploadServlet.uploadDir();
        Files.createDirectories(dir);
        String name = UUID.randomUUID() + "." + ext;
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, dir.resolve(name));
        }
        return "/uploads/" + name;
    }
}
