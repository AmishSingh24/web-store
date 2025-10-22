package com.example.ecommerce;

import com.example.ecommerce.db.Database;
import com.example.ecommerce.ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().toLowerCase().contains("windows")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            Database.init();
            new LoginFrame().setVisible(true);
        });
    }
}
