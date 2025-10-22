package com.example.ecommerce.ui;

import javax.swing.*;

public class OrdersPanel extends JPanel {
    public OrdersPanel(com.example.ecommerce.model.User user) {
        add(new JLabel("Orders (list user's orders, show status, tracking, etc.)"));
    }
}
