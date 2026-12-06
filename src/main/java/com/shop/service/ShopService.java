package com.shop.service;

import com.shop.config.Db;
import com.shop.config.DbException;
import com.shop.dao.ProductDao;
import com.shop.model.Product;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Корзина и оформление заказа. */
public final class ShopService {

    private ShopService() { }

    /**
     * Собирает данные для показа корзины. Недоступные позиции удаляются из корзины,
     * количество уменьшается до остатка на складе; о каждом изменении сообщается в warnings.
     */
    public static CartView view(Cart cart) {
        CartView view = new CartView();
        Iterator<Map.Entry<String, Integer>> it = cart.getLines().entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            String[] parts = e.getKey().split("\\|", 2);
            Product p = ProductDao.findById(Long.parseLong(parts[0]));
            String size = parts[1];
            if (p == null || !p.isActive()) {
                it.remove();
                view.getWarnings().add("Один из товаров больше недоступен и удалён из корзины.");
                continue;
            }
            int stock = p.stockFor(size);
            if (stock <= 0) {
                it.remove();
                view.getWarnings().add("«" + p.getName() + "», размер " + size + ": товар закончился и удалён из корзины.");
                continue;
            }
            int qty = e.getValue();
            if (qty > stock) {
                qty = stock;
                e.setValue(qty);
                view.getWarnings().add("«" + p.getName() + "», размер " + size + ": на складе осталось только " + stock + " шт.");
            }
            view.getLines().add(new CartLine(p, size, qty, stock));
        }
        return view;
    }

    /** Оформляет заказ: проверяет остатки, списывает их и сохраняет заказ в одной транзакции. */
    public static long placeOrder(Cart cart, Long userId, OrderForm f) throws ShopException {
        CartView view = view(cart);
        if (view.isEmpty()) throw new ShopException("Корзина пуста.");

        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                List<CartLine> lines = new ArrayList<>(view.getLines());
                for (CartLine l : lines) {
                    int changed = Db.update(c, "UPDATE dbo.ProductSizes SET Stock = Stock - ? "
                                    + "WHERE ProductId = ? AND Size = ? AND Stock >= ?",
                            l.getQuantity(), l.getProduct().getId(), l.getSize(), l.getQuantity());
                    if (changed == 0) {
                        c.rollback();
                        throw new ShopException("«" + l.getProduct().getName() + "», размер " + l.getSize()
                                + ": товара недостаточно на складе. Проверьте корзину.");
                    }
                }
                BigDecimal total = view.getTotal();
                long orderId = Db.insert(c, "INSERT INTO dbo.Orders (UserId, CustomerName, Phone, Email, Country, City, Address, Total) "
                                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        userId, f.getCustomerName(), f.getPhone(), f.getEmail(), f.getCountry(), f.getCity(), f.getAddress(), total);
                for (CartLine l : lines) {
                    Db.update(c, "INSERT INTO dbo.OrderItems (OrderId, ProductId, ProductName, Brand, Size, Price, Quantity) "
                                    + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                            orderId, l.getProduct().getId(), l.getProduct().getName(), l.getProduct().getBrand(),
                            l.getSize(), l.getProduct().getPrice(), l.getQuantity());
                }
                c.commit();
                cart.clear();
                return orderId;
            } catch (RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }
}
