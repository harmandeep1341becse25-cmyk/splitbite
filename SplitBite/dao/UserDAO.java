package dao;

import model.User;
import java.sql.*;

public class UserDAO {
    public boolean register(String name, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO Users(name,email,password) VALUES(?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, email); ps.setString(3, passwordHash);
            return ps.executeUpdate() == 1;
        }
    }

    public User login(String email, String passwordHash) throws SQLException {
        String sql = "SELECT user_id,name,email,password FROM Users WHERE email=? AND password=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email); ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new User(rs.getInt("user_id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("password"));
            }
        }
        return null;
    }
}
