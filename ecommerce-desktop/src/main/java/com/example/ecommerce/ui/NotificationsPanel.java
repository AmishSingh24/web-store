package com.example.ecommerce.ui;

import javax.swing.*;

public class NotificationsPanel extends JPanel {
    public NotificationsPanel(com.example.ecommerce.model.User user) {
        add(new JLabel("Notifications (pull from notifications table, mark read)"));
    }
}
