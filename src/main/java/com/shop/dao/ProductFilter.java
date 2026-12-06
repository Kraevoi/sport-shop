package com.shop.dao;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Параметры поиска товаров в каталоге. */
public class ProductFilter {

    public static final int PAGE_SIZE = 12;
    private static final Set<String> SORTS = Set.of("new", "price_asc", "price_desc", "name");

    private String q = "";
    private String brand = "";
    private long categoryId;
    private String color = "";
    private String size = "";
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String sort = "new";
    private int page = 1;

    public static ProductFilter from(HttpServletRequest req) {
        ProductFilter f = new ProductFilter();
        f.q = text(req, "q");
        f.brand = text(req, "brand");
        f.color = text(req, "color");
        f.size = text(req, "size");
        f.categoryId = parseLong(text(req, "category"));
        f.minPrice = parseMoney(text(req, "minPrice"));
        f.maxPrice = parseMoney(text(req, "maxPrice"));
        String s = text(req, "sort");
        f.sort = SORTS.contains(s) ? s : "new";
        f.page = (int) Math.max(1, parseLong(text(req, "page")));
        return f;
    }

    private static String text(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    private static long parseLong(String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static BigDecimal parseMoney(String s) {
        try {
            BigDecimal v = new BigDecimal(s.replace(',', '.'));
            return v.signum() < 0 ? null : v;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Условие WHERE (без ключевого слова) и значения параметров; только активные товары. */
    String where(List<Object> args) {
        StringBuilder w = new StringBuilder("p.IsActive = 1");
        if (!q.isEmpty()) { w.append(" AND p.Name LIKE ?"); args.add("%" + q + "%"); }
        if (!brand.isEmpty()) { w.append(" AND p.Brand = ?"); args.add(brand); }
        if (categoryId > 0) { w.append(" AND p.CategoryId = ?"); args.add(categoryId); }
        if (!color.isEmpty()) { w.append(" AND p.Color = ?"); args.add(color); }
        if (minPrice != null) { w.append(" AND p.Price >= ?"); args.add(minPrice); }
        if (maxPrice != null) { w.append(" AND p.Price <= ?"); args.add(maxPrice); }
        if (!size.isEmpty()) {
            w.append(" AND EXISTS (SELECT 1 FROM dbo.ProductSizes s WHERE s.ProductId = p.Id AND s.Size = ? AND s.Stock > 0)");
            args.add(size);
        }
        return w.toString();
    }

    String orderBy() {
        return switch (sort) {
            case "price_asc" -> "p.Price ASC, p.Id";
            case "price_desc" -> "p.Price DESC, p.Id";
            case "name" -> "p.Name ASC, p.Id";
            default -> "p.CreatedAt DESC, p.Id DESC";
        };
    }

    /** Строка запроса без номера страницы, для ссылок пагинации. */
    public String getQueryString() {
        List<String> parts = new ArrayList<>();
        add(parts, "q", q);
        add(parts, "category", categoryId > 0 ? String.valueOf(categoryId) : "");
        add(parts, "brand", brand);
        add(parts, "color", color);
        add(parts, "size", size);
        add(parts, "minPrice", minPrice == null ? "" : minPrice.toPlainString());
        add(parts, "maxPrice", maxPrice == null ? "" : maxPrice.toPlainString());
        add(parts, "sort", "new".equals(sort) ? "" : sort);
        return String.join("&", parts);
    }

    private static void add(List<String> parts, String key, String value) {
        if (!value.isEmpty()) parts.add(key + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8));
    }

    public boolean isActive() {
        return !q.isEmpty() || !brand.isEmpty() || categoryId > 0 || !color.isEmpty() || !size.isEmpty()
                || minPrice != null || maxPrice != null;
    }

    public String getQ() { return q; }
    public String getBrand() { return brand; }
    public long getCategoryId() { return categoryId; }
    public String getColor() { return color; }
    public String getSize() { return size; }
    public BigDecimal getMinPrice() { return minPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public String getSort() { return sort; }
    public int getPage() { return page; }
}
