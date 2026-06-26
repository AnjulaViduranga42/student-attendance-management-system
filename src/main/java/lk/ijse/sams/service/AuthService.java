package lk.ijse.sams.service;

import lk.ijse.sams.dao.UserDAO;
import lk.ijse.sams.entity.User;
import lk.ijse.sams.util.ValidationUtil;

import java.sql.SQLException;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws SQLException {
        if (ValidationUtil.isBlank(username) || ValidationUtil.isBlank(password)) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null || !user.isActive() || !user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid login credentials.");
        }
        return user;
    }
}
