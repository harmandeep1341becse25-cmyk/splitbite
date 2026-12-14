package service;

import dao.UserDAO;
import model.User;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class UserService {
    private UserDAO userDAO = new UserDAO();

    // SHA-256 is available in the Java standard library; raw passwords are not stored.
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte b : bytes) result.append(String.format("%02x", b));
            return result.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available.", ex);
        }
    }

    public void register(String name, String email, String password) throws SQLException {
        if (name.trim().isEmpty() || email.trim().isEmpty() || password.length() < 6)
            throw new IllegalArgumentException("Enter name/email and a password of at least 6 characters.");
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))
            throw new IllegalArgumentException("Please enter a valid email address.");
        try {
            userDAO.register(name.trim(),email.trim().toLowerCase(),hashPassword(password));
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) throw new IllegalArgumentException("That email is already registered.");
            throw ex;
        }
    }

    public User login(String email, String password) throws SQLException {
        return userDAO.login(email.trim().toLowerCase(),hashPassword(password));
    }
}
