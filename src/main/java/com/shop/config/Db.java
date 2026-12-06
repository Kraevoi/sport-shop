package com.shop.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.apache.tomcat.dbcp.dbcp2.BasicDataSource;

/** Пул соединений с SQL Server и помощники для выполнения запросов. */
public final class Db {

    private static final BasicDataSource DS = createPool();

    private Db() { }

    private static BasicDataSource createPool() {
        BasicDataSource ds = new BasicDataSource();
        ds.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        ds.setUrl(Config.get("db.url"));
        ds.setUsername(Config.get("db.user"));
        ds.setPassword(Config.get("db.password"));
        ds.setInitialSize(1);
        ds.setMaxTotal(12);
        ds.setValidationQuery("SELECT 1");
        ds.setTestOnBorrow(true);
        return ds;
    }

    public static Connection get() {
        try {
            return DS.getConnection();
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    private static void bind(PreparedStatement ps, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) {
            ps.setObject(i + 1, args[i]);
        }
    }

    // ----- чтение -----

    public static <T> List<T> list(Connection c, String sql, RowMapper<T> mapper, Object... args) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> res = new ArrayList<>();
                while (rs.next()) res.add(mapper.map(rs));
                return res;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static <T> List<T> list(String sql, RowMapper<T> mapper, Object... args) {
        try (Connection c = get()) {
            return list(c, sql, mapper, args);
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static <T> T one(String sql, RowMapper<T> mapper, Object... args) {
        List<T> res = list(sql, mapper, args);
        return res.isEmpty() ? null : res.get(0);
    }

    public static long count(String sql, Object... args) {
        Long n = one(sql, rs -> rs.getLong(1), args);
        return n == null ? 0 : n;
    }

    // ----- изменение -----

    public static int update(Connection c, String sql, Object... args) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static int update(String sql, Object... args) {
        try (Connection c = get()) {
            return update(c, sql, args);
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /** INSERT с возвратом значения IDENTITY. */
    public static long insert(Connection c, String sql, Object... args) {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, args);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static long insert(String sql, Object... args) {
        try (Connection c = get()) {
            return insert(c, sql, args);
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }
}
