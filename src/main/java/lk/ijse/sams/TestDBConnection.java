package lk.ijse.sams;

import lk.ijse.sams.util.DBConnection;

import java.sql.Connection;

public class TestDBConnection {

    public static void main(String[] args) {
        try {
            Connection connection = DBConnection.getInstance().getConnection();

            if (connection != null) {
                System.out.println("Database connection successful!");
            }
        } catch (Exception e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}