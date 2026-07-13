package com.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        
        if (connection == null || connection.isClosed()) {
            try {
                Properties props = new Properties();
                
                InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties");
                
                if (in == null) {
                    throw new RuntimeException("Błąd: Nie znaleziono pliku db.properties w folderze resources!");
                }
                props.load(in);

                String url = props.getProperty("db.url");
                String user = props.getProperty("db.user");
                String pass = props.getProperty("db.password");

                connection = DriverManager.getConnection(url, user, pass);
                
                connection.setAutoCommit(false);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return connection;
    }
    
    
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}