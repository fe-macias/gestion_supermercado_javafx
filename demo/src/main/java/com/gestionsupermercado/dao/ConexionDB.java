package com.gestionsupermercado.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String url = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String user = "fernando1";
    private static final String pass = "fernando123";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }
}
