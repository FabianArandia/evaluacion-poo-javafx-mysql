package com.fabian.evaluacionpoojavafxmysql.db;

import com.fabian.evaluacionpoojavafxmysql.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/hornito_lonquen";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private ConexionDB() {
    }

    /** Entrega una conexión nueva; quien la pide debe cerrarla. */
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new PersistenciaException("No se encontró el driver de MySQL.", e);
        }
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
