package org.example.servicios;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JdbcService implements AutoCloseable {

    private static final String URL = "jdbc:mysql://localhost:3307/AccesoDatos";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";
    private final Connection conexion;

    public JdbcService() throws SQLException {
        this.conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    @Override
    public void close() throws SQLException {
        conexion.close();
    }
}