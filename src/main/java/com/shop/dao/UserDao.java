package com.shop.dao;

import com.shop.config.Db;
import com.shop.model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class UserDao {

    private static final String COLS =
            "Id, FullName, City, Country, Phone, Email, PasswordHash, Role, IsBlocked, CreatedAt";

    private UserDao() { }

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("Id"));
        u.setFullName(rs.getString("FullName"));
        u.setCity(rs.getString("City"));
        u.setCountry(rs.getString("Country"));
        u.setPhone(rs.getString("Phone"));
        u.setEmail(rs.getString("Email"));
        u.setPasswordHash(rs.getString("PasswordHash"));
        u.setRole(rs.getString("Role"));
        u.setBlocked(rs.getBoolean("IsBlocked"));
        u.setCreatedAt(rs.getTimestamp("CreatedAt"));
        return u;
    }

    public static User findById(long id) {
        return Db.one("SELECT " + COLS + " FROM dbo.Users WHERE Id = ?", UserDao::map, id);
    }

    public static User findByEmail(String email) {
        return Db.one("SELECT " + COLS + " FROM dbo.Users WHERE Email = ?", UserDao::map, email);
    }

    public static List<User> search(String q) {
        if (q == null || q.isBlank()) {
            return Db.list("SELECT " + COLS + " FROM dbo.Users ORDER BY Id", UserDao::map);
        }
        String like = "%" + q.trim() + "%";
        return Db.list("SELECT " + COLS + " FROM dbo.Users WHERE FullName LIKE ? OR Email LIKE ? OR City LIKE ? "
                + "OR Country LIKE ? OR Phone LIKE ? ORDER BY Id", UserDao::map, like, like, like, like, like);
    }

    public static long countAll() {
        return Db.count("SELECT COUNT(*) FROM dbo.Users");
    }

    public static long countBlocked() {
        return Db.count("SELECT COUNT(*) FROM dbo.Users WHERE IsBlocked = 1");
    }

    public static boolean emailExists(String email, long exceptId) {
        return Db.count("SELECT COUNT(*) FROM dbo.Users WHERE Email = ? AND Id <> ?", email, exceptId) > 0;
    }

    public static long create(User u, String passwordHash) {
        return Db.insert("INSERT INTO dbo.Users (FullName, City, Country, Phone, Email, PasswordHash, Role) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                u.getFullName(), u.getCity(), u.getCountry(), u.getPhone(), u.getEmail(), passwordHash, u.getRole());
    }

    public static void updateProfile(User u) {
        Db.update("UPDATE dbo.Users SET FullName = ?, City = ?, Country = ?, Phone = ?, Email = ? WHERE Id = ?",
                u.getFullName(), u.getCity(), u.getCountry(), u.getPhone(), u.getEmail(), u.getId());
    }

    public static void updatePassword(long id, String passwordHash) {
        Db.update("UPDATE dbo.Users SET PasswordHash = ? WHERE Id = ?", passwordHash, id);
    }

    public static void setBlocked(long id, boolean blocked) {
        Db.update("UPDATE dbo.Users SET IsBlocked = ? WHERE Id = ?", blocked, id);
    }

    public static void delete(long id) {
        Db.update("DELETE FROM dbo.Users WHERE Id = ?", id);
    }
}
