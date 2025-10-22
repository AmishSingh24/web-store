package com.example.ecommerce.service;

import com.example.ecommerce.dao.UserDAO;
import com.example.ecommerce.db.Database;
import com.example.ecommerce.model.User;
import com.example.ecommerce.util.PasswordHasher;

import java.sql.*;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String email, char[] password) throws Exception {
        User u = userDAO.findByEmail(email);
        if (u == null || !u.active) return null;
        byte[] salt;
        byte[] hash;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT password_salt, password_hash FROM users WHERE id=?")) {
            ps.setInt(1, u.id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                salt = rs.getBytes(1);
                hash = rs.getBytes(2);
            }
        }
        if (PasswordHasher.verify(password, salt, hash)) {
            return u;
        }
        return null;
    }

    public User register(String email, String first, String last, char[] password) throws Exception {
        return new UserDAO().register(email, first, last, password);
    }
}
