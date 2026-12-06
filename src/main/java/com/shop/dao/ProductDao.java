package com.shop.dao;

import com.shop.config.Db;
import com.shop.model.Product;
import com.shop.model.SizeStock;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ProductDao {

    private static final String SELECT =
            "SELECT p.Id, p.Name, p.Brand, p.Description, p.Price, p.CategoryId, c.Name AS CategoryName, p.Color, "
                    + "p.ImageUrl, p.IsActive, p.CreatedAt, "
                    + "(SELECT COALESCE(SUM(s.Stock), 0) FROM dbo.ProductSizes s WHERE s.ProductId = p.Id) AS TotalStock "
                    + "FROM dbo.Products p JOIN dbo.Categories c ON c.Id = p.CategoryId ";

    private ProductDao() { }

    private static Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getLong("Id"));
        p.setName(rs.getString("Name"));
        p.setBrand(rs.getString("Brand"));
        p.setDescription(rs.getString("Description"));
        p.setPrice(rs.getBigDecimal("Price"));
        p.setCategoryId(rs.getLong("CategoryId"));
        p.setCategoryName(rs.getString("CategoryName"));
        p.setColor(rs.getString("Color"));
        p.setImageUrl(rs.getString("ImageUrl"));
        p.setActive(rs.getBoolean("IsActive"));
        p.setCreatedAt(rs.getTimestamp("CreatedAt"));
        p.setTotalStock(rs.getInt("TotalStock"));
        return p;
    }

    // ---------- Каталог ----------

    public static Page<Product> search(ProductFilter f) {
        List<Object> args = new ArrayList<>();
        String where = f.where(args);
        long total = Db.count("SELECT COUNT(*) FROM dbo.Products p WHERE " + where, args.toArray());

        int page = (int) Math.min(f.getPage(), Math.max(1, (total + ProductFilter.PAGE_SIZE - 1) / ProductFilter.PAGE_SIZE));
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add((page - 1) * ProductFilter.PAGE_SIZE);
        pageArgs.add(ProductFilter.PAGE_SIZE);
        List<Product> items = Db.list(SELECT + "WHERE " + where + " ORDER BY " + f.orderBy()
                + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY", ProductDao::map, pageArgs.toArray());
        return new Page<>(items, total, page, ProductFilter.PAGE_SIZE);
    }

    public static List<String> brands() {
        return Db.list("SELECT DISTINCT Brand FROM dbo.Products WHERE IsActive = 1 ORDER BY Brand", rs -> rs.getString(1));
    }

    public static List<String> colors() {
        return Db.list("SELECT DISTINCT Color FROM dbo.Products WHERE IsActive = 1 ORDER BY Color", rs -> rs.getString(1));
    }

    public static List<String> sizes() {
        return Db.list("SELECT s.Size FROM dbo.ProductSizes s JOIN dbo.Products p ON p.Id = s.ProductId "
                + "WHERE p.IsActive = 1 GROUP BY s.Size "
                + "ORDER BY CASE WHEN TRY_CAST(s.Size AS INT) IS NULL THEN 0 ELSE 1 END, TRY_CAST(s.Size AS INT), "
                + "CASE s.Size WHEN 'XS' THEN 1 WHEN 'S' THEN 2 WHEN 'M' THEN 3 WHEN 'L' THEN 4 WHEN 'XL' THEN 5 "
                + "WHEN 'XXL' THEN 6 ELSE 7 END", rs -> rs.getString(1));
    }

    // ---------- Карточка ----------

    public static Product findById(long id) {
        Product p = Db.one(SELECT + "WHERE p.Id = ?", ProductDao::map, id);
        if (p != null) p.setSizes(loadSizes(id));
        return p;
    }

    public static List<SizeStock> loadSizes(long productId) {
        return Db.list("SELECT Size, Stock FROM dbo.ProductSizes WHERE ProductId = ? "
                        + "ORDER BY CASE WHEN TRY_CAST(Size AS INT) IS NULL THEN 0 ELSE 1 END, TRY_CAST(Size AS INT), "
                        + "CASE Size WHEN 'XS' THEN 1 WHEN 'S' THEN 2 WHEN 'M' THEN 3 WHEN 'L' THEN 4 WHEN 'XL' THEN 5 "
                        + "WHEN 'XXL' THEN 6 ELSE 7 END",
                rs -> new SizeStock(rs.getString("Size"), rs.getInt("Stock")), productId);
    }

    /** Другие цвета и варианты той же модели (одинаковые название и бренд). */
    public static List<Product> sameModel(Product p) {
        return Db.list(SELECT + "WHERE p.IsActive = 1 AND p.Name = ? AND p.Brand = ? AND p.Id <> ? ORDER BY p.Color",
                ProductDao::map, p.getName(), p.getBrand(), p.getId());
    }

    // ---------- Администрирование ----------

    public static List<Product> findAllAdmin(String q) {
        if (q == null || q.isBlank()) {
            return Db.list(SELECT + "ORDER BY p.Id DESC", ProductDao::map);
        }
        String like = "%" + q.trim() + "%";
        return Db.list(SELECT + "WHERE p.Name LIKE ? OR p.Brand LIKE ? OR c.Name LIKE ? ORDER BY p.Id DESC",
                ProductDao::map, like, like, like);
    }

    public static long countAll() {
        return Db.count("SELECT COUNT(*) FROM dbo.Products");
    }

    /** Сохраняет товар вместе с размерами в одной транзакции. Возвращает идентификатор товара. */
    public static long save(Product p, Map<String, Integer> sizes) {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                long id = p.getId();
                if (id == 0) {
                    id = Db.insert(c, "INSERT INTO dbo.Products (Name, Brand, Description, Price, CategoryId, Color, ImageUrl, IsActive) "
                                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                            p.getName(), p.getBrand(), blankToNull(p.getDescription()), p.getPrice(), p.getCategoryId(),
                            p.getColor(), p.getImageUrl(), p.isActive());
                } else {
                    Db.update(c, "UPDATE dbo.Products SET Name = ?, Brand = ?, Description = ?, Price = ?, CategoryId = ?, "
                                    + "Color = ?, ImageUrl = ?, IsActive = ? WHERE Id = ?",
                            p.getName(), p.getBrand(), blankToNull(p.getDescription()), p.getPrice(), p.getCategoryId(),
                            p.getColor(), p.getImageUrl(), p.isActive(), id);
                    Db.update(c, "DELETE FROM dbo.ProductSizes WHERE ProductId = ?", id);
                }
                for (Map.Entry<String, Integer> e : sizes.entrySet()) {
                    Db.update(c, "INSERT INTO dbo.ProductSizes (ProductId, Size, Stock) VALUES (?, ?, ?)",
                            id, e.getKey(), e.getValue());
                }
                c.commit();
                return id;
            } catch (RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new com.shop.config.DbException(e);
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    public static void setActive(long id, boolean active) {
        Db.update("UPDATE dbo.Products SET IsActive = ? WHERE Id = ?", active, id);
    }

    public static void delete(long id) {
        Db.update("DELETE FROM dbo.Products WHERE Id = ?", id);
    }
}
