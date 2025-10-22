package com.example.ecommerce.ui;

import com.example.ecommerce.db.Database;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class AdminDashboardPanel extends JPanel {
    private final JLabel users = new JLabel("0");
    private final JLabel products = new JLabel("0");
    private final JLabel orders = new JLabel("0");
    private final JLabel revenue = new JLabel("$0.00");

    public AdminDashboardPanel() {
        setLayout(new GridLayout(2,2,10,10));
        add(card("Users", users));
        add(card("Products", products));
        add(card("Orders", orders));
        add(card("Revenue (paid)", revenue));
        reload();
    }

    private JPanel card(String title, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 24f));
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private void reload() {
        try (Connection c = Database.getConnection(); Statement s = c.createStatement()) {
            try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM users")) { if (r.next()) users.setText(String.valueOf(r.getInt(1))); }
            try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM products")) { if (r.next()) products.setText(String.valueOf(r.getInt(1))); }
            try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM orders")) { if (r.next()) orders.setText(String.valueOf(r.getInt(1))); }
            try (ResultSet r = s.executeQuery(
                    "SELECT COALESCE(SUM(total_cents),0) FROM orders WHERE payment_status='CAPTURED'")) {
                if (r.next()) revenue.setText(String.format("$%.2f", r.getInt(1)/100.0));
            }
        } catch (Exception ignored) {}
    }
}
