package com.example.ecommerce.ui;

import com.example.ecommerce.dao.ProductDAO;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import com.example.ecommerce.service.CartService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductListPanel extends JPanel {
    private final User user;
    private final ProductDAO productDAO = new ProductDAO();
    private final CartService cartService = new CartService();
    private final JTextField search = new JTextField(20);
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID","SKU","Name","Price","Stock"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public ProductListPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout());
        JPanel top = new JPanel();
        JButton btnSearch = new JButton("Search");
        JButton btnReload = new JButton("Reload");
        JButton btnAddCart = new JButton("Add to Cart");
        top.add(new JLabel("Search:"));
        top.add(search);
        top.add(btnSearch);
        top.add(btnReload);
        top.add(btnAddCart);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e -> reload(search.getText().trim()));
        btnReload.addActionListener(e -> reload(null));
        btnAddCart.addActionListener(e -> addToCart());

        reload(null);
    }

    private void reload(String q) {
        try {
            List<Product> list = (q == null || q.isBlank()) ? productDAO.listAllActive() : productDAO.search(q);
            model.setRowCount(0);
            for (Product p : list) {
                model.addRow(new Object[]{p.id, p.sku, p.name, cents(p.priceCents) + " " + p.currency, p.stockQty});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Load failed: " + e.getMessage());
        }
    }

    private String cents(int c) { return String.format("$%.2f", c/100.0); }

    private void addToCart() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a product"); return; }
        int productId = (int) model.getValueAt(row, 0);
        String qtyStr = JOptionPane.showInputDialog(this, "Quantity:", "1");
        if (qtyStr == null) return;
        int qty;
        try { qty = Integer.parseInt(qtyStr); } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Invalid quantity"); return; }
        try {
            cartService.addToCart(user.id, productId, qty);
            JOptionPane.showMessageDialog(this, "Added to cart");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed: " + ex.getMessage());
        }
    }
}
