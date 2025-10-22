package com.example.ecommerce.ui;

import com.example.ecommerce.model.User;

import javax.swing.*;

public class MainFrame extends JFrame {
    private final User user;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(User user) {
        super("ECommerce Desktop - " + user.email + " (" + user.role + ")");
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        tabs.addTab("Products", new ProductListPanel(user));
        tabs.addTab("Cart", new CartPanel(user));
        tabs.addTab("Wishlist", new WishlistPanel(user));
        tabs.addTab("Orders", new OrdersPanel(user));
        tabs.addTab("Reviews", new ReviewsPanel(user));
        tabs.addTab("Notifications", new NotificationsPanel(user));
        tabs.addTab("Chatbot", new ChatbotPanel());

        if ("ADMIN".equalsIgnoreCase(user.role)) {
            tabs.addTab("Admin", new AdminDashboardPanel());
        }

        setContentPane(tabs);
    }
}
