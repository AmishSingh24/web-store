package com.example.ecommerce.dao;

import com.example.ecommerce.db.Database;
import com.example.ecommerce.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    public List<Product> listAllActive() throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id,sku,name,description,price_cents,currency,stock_qty,is_active FROM products WHERE is_active=1 ORDER BY id DESC")) {
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<Product> search(String query) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id,sku,name,description,price_cents,currency,stock_qty,is_active FROM products WHERE is_active=1 AND name LIKE ? ORDER BY name")) {
            ps.setString(1, "%" + query + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public Product getById(int id) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id,sku,name,description,price_cents,currency,stock_qty,is_active FROM products WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.id = rs.getInt("id");
        p.sku = rs.getString("sku");
        p.name = rs.getString("name");
        p.description = rs.getString("description");
        p.priceCents = rs.getInt("price_cents");
        p.currency = rs.getString("currency");
        p.stockQty = rs.getInt("stock_qty");
        p.active = rs.getInt("is_active") == 1;
        return p;
    }
}
