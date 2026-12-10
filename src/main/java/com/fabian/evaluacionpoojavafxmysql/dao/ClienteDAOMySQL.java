package com.fabian.evaluacionpoojavafxmysql.dao;

import com.fabian.evaluacionpoojavafxmysql.db.ConexionDB;
import com.fabian.evaluacionpoojavafxmysql.exception.PersistenciaException;
import com.fabian.evaluacionpoojavafxmysql.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class ClienteDAOMySQL implements ClienteDAO {
    private static final String SQL_BUSCAR = """
            SELECT id_cliente, nombre_completo, numero_mesa
            FROM cliente
            WHERE nombre_completo = ? AND numero_mesa = ?
            """;
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (nombre_completo, numero_mesa) VALUES (?, ?)";

    @Override
    public Optional<Cliente> buscarPorNombreYMesa(String nombreCompleto, int numeroMesa) {
        try (Connection conexion = ConexionDB.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR)) {
            sentencia.setString(1, nombreCompleto);
            sentencia.setInt(2, numeroMesa);
            try (ResultSet fila = sentencia.executeQuery()) {
                if (!fila.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Cliente(fila.getInt("id_cliente"),
                        fila.getString("nombre_completo"), fila.getInt("numero_mesa")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente.", e);
        }
    }

    @Override
    public void insertar(Connection conexion, Cliente cliente) throws SQLException {
        try (PreparedStatement sentencia =
                     conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, cliente.getNombreCompleto());
            sentencia.setInt(2, cliente.getNumeroMesa());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("MySQL no devolvió el id del cliente.");
                }
                cliente.setId(claves.getInt(1));
            }
        }
    }
}
