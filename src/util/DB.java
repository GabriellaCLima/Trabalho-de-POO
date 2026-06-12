package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    private static final String URL = "jdbc:mysql://localhost:3306/recanto_poo?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "aluno12";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}