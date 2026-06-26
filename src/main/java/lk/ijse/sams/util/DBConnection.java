package lk.ijse.sams.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static DBConnection dbConnection;
    private final Connection connection;

    private DBConnection() throws SQLException {
        // Centralized JDBC settings make it easier to change database credentials in one place.
        String url = "jdbc:mysql://localhost:3306/sams_db";
        String username = "root";
        String password = "Sgic@2030";

        connection = DriverManager.getConnection(url, username, password);
    }

    public static DBConnection getInstance() throws SQLException {
        // Reuse one connection instance for this small desktop application.
        if (dbConnection == null || dbConnection.connection.isClosed()) {
            dbConnection = new DBConnection();
        }
        return dbConnection;
    }

    public Connection getConnection() {
        return connection;
    }
}
