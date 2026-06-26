package lk.ijse.sams.dao;

import lk.ijse.sams.entity.User;
import lk.ijse.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// DAO class for user-related database operations. SQL is kept out of controllers and services.
public class UserDAO {
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection connection = DBConnection.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return map(resultSet);
            }
        }
        return null;
    }

    public int saveLecturerUser(String username, String password) throws SQLException {
        // Lecturer accounts are created with a fixed LECTURER role to protect admin-only access.
        String sql = "INSERT INTO users (username, password, role, active) VALUES (?, ?, 'LECTURER', TRUE)";
        Connection connection = DBConnection.getInstance().getConnection();
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.executeUpdate();
            ResultSet keys = statement.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Unable to create lecturer user account.");
    }

    // Maps a ResultSet row into a User entity so mapping logic is not duplicated.
    private User map(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getInt("user_id"),
                resultSet.getString("username"),
                resultSet.getString("password"),
                resultSet.getString("role"),
                resultSet.getBoolean("active")
        );
    }
}
