package com.shop.dao;

import com.shop.config.Db;
import com.shop.model.Category;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class CategoryDao {

    private static final String SELECT =
            "SELECT c.Id, c.Name, c.Description, (SELECT COUNT(*) FROM dbo.Products p WHERE p.CategoryId = c.Id) AS ProductCount "
                    + "FROM dbo.Categories c ";

    private CategoryDao() { }

    private static Category map(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getLong("Id"));
        c.setName(rs.getString("Name"));
        c.setDescription(rs.getString("Description"));
        c.setProductCount(rs.getInt("ProductCount"));
        return c;
    }

    public static List<Category> findAll() {
        return Db.list(SELECT + "ORDER BY c.Name", CategoryDao::map);
    }

    public static Category findById(long id) {
        return Db.one(SELECT + "WHERE c.Id = ?", CategoryDao::map, id);
    }

    public static boolean nameExists(String name, long exceptId) {
        return Db.count("SELECT COUNT(*) FROM dbo.Categories WHERE Name = ? AND Id <> ?", name, exceptId) > 0;
    }

    public static long create(String name, String description) {
        return Db.insert("INSERT INTO dbo.Categories (Name, Description) VALUES (?, ?)", name, description);
    }

    public static void update(long id, String name, String description) {
        Db.update("UPDATE dbo.Categories SET Name = ?, Description = ? WHERE Id = ?", name, description, id);
    }

    public static void delete(long id) {
        Db.update("DELETE FROM dbo.Categories WHERE Id = ?", id);
    }
}
