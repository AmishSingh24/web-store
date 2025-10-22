package com.example.ecommerce.ui;

import com.example.ecommerce.dao.CartDAO;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.User;
import com.example.ecommerce.service.OrderService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CartPanel extends JPanel {
    private final User user;
    private final CartDAO cartDAO = new CartDAO();
    private final OrderService orderService = new OrderService();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Product","Qty","Unit Price","Subtotal"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel totalLabel = new JLabel("$0.00");

    public CartPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout());
        JPanel top = new JPanel();
        JButton btnReload = new JButton("Reload");
        JButton btnRemove = new JButton("Remove");
        JButton btnCheckout = new JButton("Checkout");
        top.add(btnReload); top.add(btnRemove); top.add(btnCheckout);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(totalLabel, BorderLayout.SOUTH);

        btnReload.addActionListener(e -> reload());
        btnRemove.addActionListener(e -> remove());
        btnCheckout.addActionListener(e -> checkout());

        reload();
    }

    private void reload() {
        try {
            List<CartItem> items = cartDAO.getCart(user.id);
            model.setRowCount(0);
            int total = 0;
            for (CartItem i : items) {
                int sub = i.unitPriceCents * i.quantity;
                total += sub;
                model.addRow(new Object[]{i.id, i.productName, i.quantity, cents(i.unitPriceCents), cents(sub)});
            }
            totalLabel.setText("Items total: " + cents(total));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Load failed: " + e.getMessage());
        }
    }

    private String cents(int c) { return String.format("$%.2f", c/100.0); }

    private void remove() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) model.getValueAt(row, 0);
        try {
            cartDAO.removeItem(id);
            reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Remove failed: " + e.getMessage());
        }
    }

    private void checkout() {
        JTextField card = new JTextField("4242424242424242");
        JTextField holder = new JTextField("JOHN TEST");
        JTextField exp = new JTextField("12/30");
        JTextField cvv = new JTextField("123");
        JPanel panel = new JPanel(new GridLayout(0,1));
        panel.add(new JLabel("Card Number:")); panel.add(card);
        panel.add(new JLabel("Card Holder:")); panel.add(holder);
        panel.add(new JLabel("Expiry (MM/YY):")); panel.add(exp);
        panel.add(new JLabel("CVV:")); panel.add(cvv);
        int ok = JOptionPane.showConfirmDialog(this, panel, "Payment", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            int orderId = orderService.checkout(user.id, card.getText().trim(), holder.getText().trim(), exp.getText().trim(), cvv.getText().trim());
            JOptionPane.showMessageDialog(this, "Order placed: #" + orderId);
            reload();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Checkout failed: " + ex.getMessage());
        }
    }
}
