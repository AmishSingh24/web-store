package com.example.ecommerce.ui;

import com.example.ecommerce.model.User;
import com.example.ecommerce.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField email = new JTextField("admin@local", 20);
    private final JPasswordField password = new JPasswordField("admin123", 20);
    private final AuthService auth = new AuthService();

    public LoginFrame() {
        super("Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(360, 200);
        setLocationRelativeTo(null);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.gridx=0; c.gridy=0; c.anchor=GridBagConstraints.EAST; p.add(new JLabel("Email:"), c);
        c.gridx=1; c.anchor=GridBagConstraints.WEST; p.add(email, c);
        c.gridx=0; c.gridy=1; c.anchor=GridBagConstraints.EAST; p.add(new JLabel("Password:"), c);
        c.gridx=1; c.anchor=GridBagConstraints.WEST; p.add(password, c);

        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register");
        JPanel actions = new JPanel(); actions.add(btnLogin); actions.add(btnRegister);
        c.gridx=0; c.gridy=2; c.gridwidth=2; c.anchor=GridBagConstraints.CENTER; p.add(actions, c);

        setContentPane(p);

        btnLogin.addActionListener(e -> doLogin());
        btnRegister.addActionListener(e -> doRegister());
    }

    private void doLogin() {
        try {
            User u = auth.login(email.getText().trim(), password.getPassword());
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Login", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dispose();
            new MainFrame(u).setVisible(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage());
        }
    }

    private void doRegister() {
        String em = JOptionPane.showInputDialog(this, "Email:");
        if (em == null || em.isBlank()) return;
        JPasswordField pf = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(this, pf, "Choose password", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            auth.register(em.trim(), "", "", pf.getPassword());
            JOptionPane.showMessageDialog(this, "Registration complete. Please login.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage());
        }
    }
}
