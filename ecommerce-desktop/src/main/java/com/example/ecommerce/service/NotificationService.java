package com.example.ecommerce.service;

import com.example.ecommerce.db.Database;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class NotificationService {
    public void notifyUser(Integer userId, String type, String message) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO notifications(user_id,type,message) VALUES(?,?,?)")) {
            if (userId == null) ps.setNull(1, java.sql.Types.INTEGER); else ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setString(3, message);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        showTray(message);
    }

    private void showTray(String message) {
        try {
            if (!SystemTray.isSupported()) return;
            SystemTray tray = SystemTray.getSystemTray();
            TrayIcon icon = null;
            for (TrayIcon ti : tray.getTrayIcons()) { icon = ti; break; }
            if (icon == null) {
                java.awt.Image image = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                icon = new TrayIcon(image, "Notifications");
                icon.setImageAutoSize(true);
                tray.add(icon);
            }
            icon.displayMessage("ECommerce", message, TrayIcon.MessageType.INFO);
        } catch (Exception ignored) {}
    }
}
