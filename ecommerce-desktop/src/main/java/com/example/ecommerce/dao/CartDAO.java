package com.example.ecommerce.dao;

import com.example.ecommerce.db.Database;
import com.example.ecommerce.model.CartItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    public List<CartItem> getCart(int userId) throws Exception {
        String sql = "SELECT c.id, c.user_id, c.product_id, c.quantity, c.unit_price_cents, p.name AS product_name " +
                "FROM cart_items c JOIN products p ON c.product_id=p.id WHERE c.user_id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<CartItem> list = new ArrayList<>();
                while (rs.next()) {
                    CartItem ci = new CartItem();
                    ci.id = rs.getInt("id");
                    ci.userId = rs.getInt("user_id");
                    ci.productId = rs.getInt("product_id");
                    ci.quantity = rs.getInt("quantity");
                    ci.unitPriceCents = rs.getInt("unit_price_cents");
                    ci.productName = rs.getString("product_name");
                    list.add(ci);
                }
                return list;
            }
        }
    }

    public void addOrIncrement(int userId, int productId, int unitPriceCents, int qty) throws Exception {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement sel = conn.prepareStatement("SELECT id,quantity FROM cart_items WHERE user_id=? AND product_id=?")) {
                    sel.setInt(1, userId);
                    sel.setInt(2, productId);
                    try (ResultSet rs = sel.executeQuery()) {
                        if (rs.next()) {
                            int id = rs.getInt("id");
                            int newQty = rs.getInt("quantity") + qty;
                            try (PreparedStatement upd = conn.prepareStatement("UPDATE cart_items SET quantity=? WHERE id=?")) {
                                upd.setInt(1, newQty);
                                upd.setInt(2, id);
                                upd.executeUpdate();
                            }
                        } else {
                            try (PreparedStatement ins = conn.prepareStatement(
                                    "INSERT INTO cart_items(user_id,product_id,quantity,unit_price_cents) VALUES(?,?,?,?)")) {
                                ins.setInt(1, userId);
                                ins.setInt(2, productId);
                                ins.setInt(3, qty);
                                ins.setInt(4, unitPriceCents);
                                ins.executeUpdate();
                            }
                        }
                    }
                }
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateQty(int cartItemId, int quantity) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE cart_items SET quantity=? WHERE id=?")) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);
            ps.executeUpdate();
        }
    }

    public void removeItem(int cartItemId) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM cart_items WHERE id=?")) {
            ps.setInt(1, cartItemId);
            ps.executeUpdate();
        }
    }

    public void clearCart(int userId) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM cart_items WHERE user_id=?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }
}
