
package model;

import java.sql.DriverManager;
import javax.swing.JOptionPane;
import java.sql.*;
import java.sql.Connection;

public class CConnection {
  private static final String USERNAME = "root";
    private static final String PASSWORD = "root";
    private static final String URL = "jdbc:mysql://localhost:3306/cafe2?useSSL=false&serverTimezone=UTC";

    private static Connection con = null;

    public static Connection getConnection() {
        if (con == null) {  // เชื่อมต่อฐานข้อมูลครั้งเดียว
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println(" Database connected successfully!");
            } catch (ClassNotFoundException | SQLException e) {
                JOptionPane.showMessageDialog(null, "Database Connection Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return con;
    }
    
}
