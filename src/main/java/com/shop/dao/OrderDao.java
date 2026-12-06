package com.shop.dao;

import com.shop.config.Db;
import com.shop.model.Order;
import com.shop.model.OrderItem;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class OrderDao {

    private static final String SELECT =
            "SELECT Id, UserId, CustomerName, Phone, Email, Country, City, Address, Status, Total, CreatedAt FROM dbo.Orders ";

    private OrderDao() { }

    private static Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("Id"));
        long uid = rs.getLong("UserId");
        o.setUserId(rs.wasNull() ? null : uid);
        o.setCustomerName(rs.getString("CustomerName"));
        o.setPhone(rs.getString("Phone"));
        o.setEmail(rs.getString("Email"));
        o.setCountry(rs.getString("Country"));
        o.setCity(rs.getString("City"));
        o.setAddress(rs.getString("Address"));
        o.setStatus(rs.getString("Status"));
        o.setTotal(rs.getBigDecimal("Total"));
        o.setCreatedAt(rs.getTimestamp("CreatedAt"));
        return o;
    }

    private static OrderItem mapItem(ResultSet rs) throws SQLException {
        OrderItem i = new OrderItem();
        i.setId(rs.getLong("Id"));
        i.setOrderId(rs.getLong("OrderId"));
        long pid = rs.getLong("ProductId");
        i.setProductId(rs.wasNull() ? null : pid);
        i.setProductName(rs.getString("ProductName"));
        i.setBrand(rs.getString("Brand"));
        i.setSize(rs.getString("Size"));
        i.setPrice(rs.getBigDecimal("Price"));
        i.setQuantity(rs.getInt("Quantity"));
        return i;
    }

    public static Order findById(long id) {
        Order o = Db.one(SELECT + "WHERE Id = ?", OrderDao::map, id);
        if (o != null) {
            o.setItems(Db.list("SELECT Id, OrderId, ProductId, ProductName, Brand, Size, Price, Quantity "
                    + "FROM dbo.OrderItems WHERE OrderId = ? ORDER BY Id", OrderDao::mapItem, id));
        }
        return o;
    }

    /** История заказов пользователя, новые сверху, сразу с позициями. */
    public static List<Order> findByUser(long userId) {
        List<Order> orders = Db.list(SELECT + "WHERE UserId = ? ORDER BY CreatedAt DESC, Id DESC", OrderDao::map, userId);
        if (orders.isEmpty()) return orders;
        Map<Long, Order> byId = new HashMap<>();
        for (Order o : orders) byId.put(o.getId(), o);
        List<OrderItem> items = Db.list("SELECT i.Id, i.OrderId, i.ProductId, i.ProductName, i.Brand, i.Size, i.Price, i.Quantity "
                + "FROM dbo.OrderItems i JOIN dbo.Orders o ON o.Id = i.OrderId WHERE o.UserId = ? ORDER BY i.Id",
                OrderDao::mapItem, userId);
        for (OrderItem i : items) byId.get(i.getOrderId()).getItems().add(i);
        return orders;
    }

    public static long countByUser(long userId) {
        return Db.count("SELECT COUNT(*) FROM dbo.Orders WHERE UserId = ?", userId);
    }
}
