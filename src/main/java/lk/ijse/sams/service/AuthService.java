package lk.ijse.sams.service;

import lk.ijse.sams.dao.UserDAO;
import lk.ijse.sams.entity.User;
import lk.ijse.sams.util.ValidationUtil;

import java.sql.SQLException;

// Service class for login validation and role-aware authentication.
public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws SQLException {
        // Validate user input before touching the database.
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        User user = userDAO.findByUsername(username.trim());
        // Keep all login failure messages generic for better security.
        if (user == null || !user.isActive() || !user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid login credentials.");
        }
        return user;
    }
}
