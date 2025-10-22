package com.example.ecommerce.service;

import com.example.ecommerce.db.Database;

import java.sql.*;
import java.util.List;
import com.example.ecommerce.dao.CartDAO;
import com.example.ecommerce.model.CartItem;

public class OrderService {
    private final PaymentProvider payment = new MockPaymentProvider();
    private final ShippingService shipping = new ShippingService();
    private final CartDAO cartDAO = new CartDAO();
    private final NotificationService notifier = new NotificationService();

    public int checkout(int userId, String paymentCardNumber, String holder, String exp, String cvv) throws Exception {
        List<CartItem> items = cartDAO.getCart(userId);
        if (items.isEmpty()) throw new IllegalStateException("Cart is empty");

        int itemsTotal = items.stream().mapToInt(i -> i.unitPriceCents * i.quantity).sum();
        int shippingCents = shipping.flatRateCents();
        int total = itemsTotal + shippingCents;

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO orders(user_id,status,total_cents,currency,shipping_cost_cents,payment_status,payment_method,shipping_method) " +
                                "VALUES(?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, "CREATED");
                    ps.setInt(3, total);
                    ps.setString(4, "USD");
                    ps.setInt(5, shippingCents);
                    ps.setString(6, "PENDING");
                    ps.setString(7, "CARD");
                    ps.setString(8, "FLAT");
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); orderId = keys.getInt(1); }
                }

                for (CartItem ci : items) {
                    try (PreparedStatement p1 = conn.prepareStatement("INSERT INTO order_items(order_id,product_id,product_name,quantity,unit_price_cents) VALUES(?,?,?,?,?)")) {
                        p1.setInt(1, orderId);
                        p1.setInt(2, ci.productId);
                        p1.setString(3, ci.productName);
                        p1.setInt(4, ci.quantity);
                        p1.setInt(5, ci.unitPriceCents);
                        p1.executeUpdate();
                    }
                    try (PreparedStatement check = conn.prepareStatement("SELECT stock_qty FROM products WHERE id=?")) {
                        check.setInt(1, ci.productId);
                        try (ResultSet rs = check.executeQuery()) {
                            if (!rs.next() || rs.getInt(1) < ci.quantity) {
                                throw new IllegalStateException("Insufficient stock for " + ci.productName);
                            }
                        }
                    }
                    try (PreparedStatement upd = conn.prepareStatement("UPDATE products SET stock_qty=stock_qty-? WHERE id=?")) {
                        upd.setInt(1, ci.quantity);
                        upd.setInt(2, ci.productId);
                        upd.executeUpdate();
                    }
                    try (PreparedStatement mov = conn.prepareStatement(
                            "INSERT INTO inventory_movements(product_id,change_qty,reason) VALUES(?,?,?)")) {
                        mov.setInt(1, ci.productId);
                        mov.setInt(2, -ci.quantity);
                        mov.setString(3, "ORDER");
                        mov.executeUpdate();
                    }
                }

                PaymentProvider.Result pay = payment.charge(total, "USD", paymentCardNumber, holder, exp, cvv);
                try (PreparedStatement updOrder = conn.prepareStatement("UPDATE orders SET payment_status=?, status=?, updated_at=CURRENT_TIMESTAMP WHERE id=?")) {
                    updOrder.setString(1, pay.success ? "CAPTURED" : "FAILED");
                    updOrder.setString(2, pay.success ? "PAID" : "CREATED");
                    updOrder.setInt(3, orderId);
                    updOrder.executeUpdate();
                }
                try (PreparedStatement insPay = conn.prepareStatement(
                        "INSERT INTO payments(order_id,amount_cents,currency,provider,provider_txn_id,status) VALUES(?,?,?,?,?,?)")) {
                    insPay.setInt(1, orderId);
                    insPay.setInt(2, total);
                    insPay.setString(3, "USD");
                    insPay.setString(4, "MOCK");
                    insPay.setString(5, pay.txnId);
                    insPay.setString(6, pay.success ? "SUCCESS" : "FAILED");
                    insPay.executeUpdate();
                }

                if (!pay.success) {
                    conn.rollback();
                    notifier.notifyUser(userId, "PAYMENT", "Payment failed");
                    throw new IllegalStateException("Payment failed: " + pay.error);
                }

                try (PreparedStatement clr = conn.prepareStatement("DELETE FROM cart_items WHERE user_id=?")) {
                    clr.setInt(1, userId);
                    clr.executeUpdate();
                }

                conn.commit();
                notifier.notifyUser(userId, "ORDER", "Order #" + orderId + " placed successfully");
                return orderId;
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
