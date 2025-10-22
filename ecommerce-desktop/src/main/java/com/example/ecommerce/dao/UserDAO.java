package com.example.ecommerce.dao;

import com.example.ecommerce.db.Database;
import com.example.ecommerce.model.User;

import java.sql.*;

public class UserDAO {
    public User findByEmail(String email) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id,email,first_name,last_name,role,is_active FROM users WHERE email=?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = new User();
                u.id = rs.getInt("id");
                u.email = rs.getString("email");
                u.firstName = rs.getString("first_name");
                u.lastName = rs.getString("last_name");
                u.role = rs.getString("role");
                u.active = rs.getInt("is_active") == 1;
                return u;
            }
        }
    }

    public byte[] getHash(int userId) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT password_hash FROM users WHERE id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBytes(1) : null;
            }
        }
    }

    public byte[] getSalt(int userId) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT password_salt FROM users WHERE id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBytes(1) : null;
            }
        }
    }

    public User findAuthByEmail(String email) throws Exception {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id,email,first_name,last_name,role,is_active FROM users WHERE email=?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = new User();
                u.id = rs.getInt("id");
                u.email = rs.getString("email");
                u.firstName = rs.getString("first_name");
                u.lastName = rs.getString("last_name");
                u.role = rs.getString("role");
                u.active = rs.getInt("is_active") == 1;
                return u;
            }
        }
    }

    public User register(String email, String first, String last, char[] password) throws Exception {
        byte[] salt = com.example.ecommerce.util.PasswordHasher.generateSalt();
        byte[] hash = com.example.ecommerce.util.PasswordHasher.hash(password, salt);
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO users(email,password_hash,password_salt,first_name,last_name,role) VALUES(?,?,?,?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, email);
            ps.setBytes(2, hash);
            ps.setBytes(3, salt);
            ps.setString(4, first);
            ps.setString(5, last);
            ps.setString(6, "CUSTOMER");
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    User u = new User();
                    u.id = keys.getInt(1);
                    u.email = email;
                    u.firstName = first;
                    u.lastName = last;
                    u.role = "CUSTOMER";
                    u.active = true;
                    return u;
                }
            }
        }
        throw new RuntimeException("Registration failed");
    }
}
